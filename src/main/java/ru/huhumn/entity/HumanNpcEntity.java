package ru.huhumn.entity;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Persistent civilian NPC with deterministic identity, personality-driven movement
 * and a small bounded memory of players it has met.
 */
public class HumanNpcEntity extends PathfinderMob {
    private static final int MAX_REMEMBERED_PLAYERS = 12;

    private static final EntityDataAccessor<Float> HEIGHT_SCALE =
            SynchedEntityData.defineId(HumanNpcEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> APPEARANCE_SEED =
            SynchedEntityData.defineId(HumanNpcEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> GENDER =
            SynchedEntityData.defineId(HumanNpcEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Byte> PERSONALITY =
            SynchedEntityData.defineId(HumanNpcEntity.class, EntityDataSerializers.BYTE);

    // Insertion order is deliberately used: the oldest remembered player is evicted first.
    private final Map<UUID, PlayerMemory> playerMemories = new LinkedHashMap<>();

    public HumanNpcEntity(EntityType<? extends HumanNpcEntity> type, Level level) {
        super(type, level);
        if (!level.isClientSide) {
            generateIdentity();
            applyPersonalityAttributes();
        }
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 20.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.25D)
                .add(Attributes.FOLLOW_RANGE, 24.0D);
    }

    @Override
    protected void registerGoals() {
        // Any NPC can panic after being hurt; selected personalities also avoid monsters and armed players.
        this.goalSelector.addGoal(0, new PanicGoal(this, 1.25D));
        this.goalSelector.addGoal(1, new AvoidEntityGoal<Monster>(this, Monster.class, 8.0F, 1.0D, 1.25D) {
            @Override
            public boolean canUse() {
                return getPersonality().avoidsMonsters() && super.canUse();
            }
        });
        this.goalSelector.addGoal(2, new AvoidEntityGoal<Player>(this, Player.class, 10.0F,
                1.0D, 1.35D,
                entity -> entity instanceof Player target && shouldAvoidPlayer(target)));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.8D));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (level().isClientSide) {
            return InteractionResult.SUCCESS;
        }

        PlayerMemory memory = memoryFor(player.getUUID());
        boolean firstMeeting = memory.encounters == 0;
        boolean armed = isPlayerArmed(player);
        long now = level().getGameTime();

        // Relationship changes are throttled to one update every five seconds per player.
        // Dialogue itself remains responsive, but repeated clicks cannot instantly farm trust.
        if (memory.lastInteractionTick == Long.MIN_VALUE || now - memory.lastInteractionTick >= 100L) {
            memory.encounters = Math.min(999, memory.encounters + 1);
            if (armed) {
                memory.fear = clamp(memory.fear + 10, 0, 100);
                memory.trust = clamp(memory.trust - 2, -100, 100);
            } else {
                memory.trust = clamp(memory.trust + trustGain(), -100, 100);
                memory.fear = Math.max(0, memory.fear - 5);
            }
            memory.lastInteractionTick = now;
        }

        String npcName = getNpcName();
        player.sendSystemMessage(Component.literal(npcName + ": " + dialogueFor(memory, firstMeeting, armed)));
        return InteractionResult.CONSUME;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean damaged = super.hurt(source, amount);
        if (damaged && !level().isClientSide && source.getEntity() instanceof Player attacker) {
            PlayerMemory memory = memoryFor(attacker.getUUID());
            int impact = Math.max(12, (int) Math.ceil(amount * 5.0F));
            memory.trust = clamp(memory.trust - impact, -100, 100);
            memory.fear = clamp(memory.fear + Math.max(20, (int) Math.ceil(amount * 7.0F)), 0, 100);
            memory.encounters = Math.max(1, memory.encounters);
        }
        return damaged;
    }

    private boolean shouldAvoidPlayer(Player player) {
        if (getPersonality().avoidsMonsters() && isPlayerArmed(player)) {
            return true;
        }
        PlayerMemory memory = this.playerMemories.get(player.getUUID());
        return memory != null && memory.fear >= 55;
    }

    private int trustGain() {
        return switch (getPersonality()) {
            case FRIENDLY -> 7;
            case CURIOUS -> 5;
            case NERVOUS -> 3;
            case BOLD -> 3;
            case CALM -> 4;
            case LAZY -> 2;
        };
    }

    private String dialogueFor(PlayerMemory memory, boolean firstMeeting, boolean armed) {
        if (memory.fear >= 65) {
            return armed
                    ? "Убери оружие... Я не хочу снова пострадать."
                    : "Я помню, что произошло. Мне пока трудно тебе доверять.";
        }
        if (memory.trust <= -35) {
            return "После прошлого раза мне нечего тебе сказать.";
        }
        if (armed) {
            return switch (getPersonality()) {
                case NERVOUS -> "Пожалуйста, не направляй это на меня.";
                case FRIENDLY -> "Давай поговорим, когда ты уберёшь оружие.";
                case CURIOUS -> "Это выглядит опасно. Зачем ты носишь это с собой?";
                case BOLD -> "С оружием наперевес разговор не получится.";
                case LAZY -> "Можно без этого? Мне и так спокойно не сидится.";
                case CALM -> "Я предпочёл бы разговаривать без оружия.";
            };
        }
        if (memory.trust >= 35) {
            return switch (getPersonality()) {
                case FRIENDLY -> "Рад снова тебя видеть! Как дела?";
                case CURIOUS -> "О, ты вернулся. Что интересного произошло?";
                case NERVOUS -> "Привет... С тобой я уже немного спокойнее.";
                case BOLD -> "Снова встретились. Ну, что нового?";
                case LAZY -> "А, опять ты. Присесть бы где-нибудь...";
                case CALM -> "Приятно снова тебя видеть.";
            };
        }
        if (firstMeeting) {
            return switch (getPersonality()) {
                case FRIENDLY -> "Привет! Рад познакомиться.";
                case CURIOUS -> "О, незнакомец! Ты здесь недавно?";
                case NERVOUS -> "Эм... привет. Ты что-то хотел?";
                case BOLD -> "Здорово. Что привело тебя сюда?";
                case LAZY -> "Привет... Только недолго, ладно?";
                case CALM -> "Здравствуйте. Хорошего тебе дня.";
            };
        }
        return switch (getPersonality()) {
            case FRIENDLY -> "Привет! Чем могу помочь?";
            case CURIOUS -> "Есть новости? Я люблю узнавать новое.";
            case NERVOUS -> "А... снова ты. Всё в порядке?";
            case BOLD -> "Ну что, какие планы?";
            case LAZY -> "Привет. Сегодня что-нибудь интересное происходит?";
            case CALM -> "Снова здравствуй.";
        };
    }

    private PlayerMemory memoryFor(UUID playerId) {
        PlayerMemory memory = this.playerMemories.remove(playerId);
        if (memory == null) {
            memory = new PlayerMemory();
        }
        this.playerMemories.put(playerId, memory);
        while (this.playerMemories.size() > MAX_REMEMBERED_PLAYERS) {
            Iterator<UUID> iterator = this.playerMemories.keySet().iterator();
            if (iterator.hasNext()) {
                iterator.next();
                iterator.remove();
            }
        }
        return memory;
    }

    private String getNpcName() {
        return getCustomName() == null
                ? NpcNameGenerator.generate(getAppearanceSeed(), isFemale())
                : getCustomName().getString();
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.VILLAGER_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.VILLAGER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.VILLAGER_DEATH;
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(HEIGHT_SCALE, 1.0F);
        this.entityData.define(APPEARANCE_SEED, 0);
        this.entityData.define(GENDER, 0);
        this.entityData.define(PERSONALITY, (byte) NpcPersonality.CALM.ordinal());
    }

    private void generateIdentity() {
        this.entityData.set(HEIGHT_SCALE, 0.88F + this.random.nextFloat() * 0.27F);
        this.entityData.set(APPEARANCE_SEED, this.random.nextInt());
        this.entityData.set(GENDER, this.random.nextInt(2));
        this.entityData.set(PERSONALITY, (byte) this.random.nextInt(NpcPersonality.values().length));
        setCustomName(Component.literal(NpcNameGenerator.generate(getAppearanceSeed(), isFemale())));
    }

    public float getHeightScale() {
        return this.entityData.get(HEIGHT_SCALE);
    }

    public int getAppearanceSeed() {
        return this.entityData.get(APPEARANCE_SEED);
    }

    public boolean isFemale() {
        return this.entityData.get(GENDER) == 1;
    }

    public NpcPersonality getPersonality() {
        int id = Byte.toUnsignedInt(this.entityData.get(PERSONALITY));
        return NpcPersonality.byId(id);
    }

    private static boolean isPlayerArmed(Player player) {
        return isWeapon(player.getMainHandItem().getItem()) || isWeapon(player.getOffhandItem().getItem());
    }

    private static boolean isWeapon(net.minecraft.world.item.Item item) {
        return item instanceof SwordItem || item instanceof AxeItem || item instanceof BowItem
                || item instanceof CrossbowItem || item instanceof TridentItem;
    }

    private void applyPersonalityAttributes() {
        if (getAttribute(Attributes.MOVEMENT_SPEED) != null) {
            getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(getPersonality().movementSpeed());
        }
    }

    @Override
    public EntityDimensions getDimensions(Pose pose) {
        float widthScale = NpcAppearance.fromSeed(getAppearanceSeed()).bodyType().widthScale();
        return super.getDimensions(pose).scale(widthScale, getHeightScale());
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (HEIGHT_SCALE.equals(key) || APPEARANCE_SEED.equals(key)) {
            this.refreshDimensions();
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putFloat("HeightScale", getHeightScale());
        tag.putInt("AppearanceSeed", getAppearanceSeed());
        tag.putInt("Gender", this.entityData.get(GENDER));
        tag.putByte("Personality", this.entityData.get(PERSONALITY));

        ListTag memories = new ListTag();
        for (Map.Entry<UUID, PlayerMemory> entry : this.playerMemories.entrySet()) {
            CompoundTag memoryTag = new CompoundTag();
            memoryTag.putUUID("Player", entry.getKey());
            memoryTag.putInt("Trust", entry.getValue().trust);
            memoryTag.putInt("Fear", entry.getValue().fear);
            memoryTag.putInt("Encounters", entry.getValue().encounters);
            memoryTag.putLong("LastInteractionTick", entry.getValue().lastInteractionTick);
            memories.add(memoryTag);
        }
        tag.put("PlayerMemories", memories);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("HeightScale")) this.entityData.set(HEIGHT_SCALE, tag.getFloat("HeightScale"));
        if (tag.contains("AppearanceSeed")) this.entityData.set(APPEARANCE_SEED, tag.getInt("AppearanceSeed"));
        if (tag.contains("Gender")) this.entityData.set(GENDER, tag.getInt("Gender"));
        if (tag.contains("Personality")) this.entityData.set(PERSONALITY, tag.getByte("Personality"));

        this.playerMemories.clear();
        if (tag.contains("PlayerMemories", Tag.TAG_LIST)) {
            ListTag memories = tag.getList("PlayerMemories", Tag.TAG_COMPOUND);
            for (int i = 0; i < memories.size(); i++) {
                CompoundTag memoryTag = memories.getCompound(i);
                if (!memoryTag.hasUUID("Player")) continue;
                PlayerMemory memory = new PlayerMemory();
                memory.trust = clamp(memoryTag.getInt("Trust"), -100, 100);
                memory.fear = clamp(memoryTag.getInt("Fear"), 0, 100);
                memory.encounters = clamp(memoryTag.getInt("Encounters"), 0, 999);
                memory.lastInteractionTick = memoryTag.contains("LastInteractionTick")
                        ? memoryTag.getLong("LastInteractionTick") : Long.MIN_VALUE;
                this.playerMemories.put(memoryTag.getUUID("Player"), memory);
                if (this.playerMemories.size() > MAX_REMEMBERED_PLAYERS) {
                    Iterator<UUID> iterator = this.playerMemories.keySet().iterator();
                    iterator.next();
                    iterator.remove();
                }
            }
        }

        this.applyPersonalityAttributes();
        this.refreshDimensions();
    }

    private static final class PlayerMemory {
        private int trust;
        private int fear;
        private int encounters;
        private long lastInteractionTick = Long.MIN_VALUE;
    }
}
