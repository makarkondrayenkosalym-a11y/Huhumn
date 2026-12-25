package ru.huhumn.entity;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.chat.Component;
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

public class HumanNpcEntity extends PathfinderMob {
    private static final EntityDataAccessor<Float> HEIGHT_SCALE =
            SynchedEntityData.defineId(HumanNpcEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> APPEARANCE_SEED =
            SynchedEntityData.defineId(HumanNpcEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> GENDER =
            SynchedEntityData.defineId(HumanNpcEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Byte> PERSONALITY =
            SynchedEntityData.defineId(HumanNpcEntity.class, EntityDataSerializers.BYTE);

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
        // Damage triggers a short panic escape; selected personalities also avoid monsters and armed players.
        this.goalSelector.addGoal(0, new PanicGoal(this, 1.25D));
        this.goalSelector.addGoal(1, new AvoidEntityGoal<Monster>(this, Monster.class, 8.0F, 1.0D, 1.25D) {
            @Override
            public boolean canUse() {
                return getPersonality().avoidsMonsters() && super.canUse();
            }
        });
        this.goalSelector.addGoal(2, new AvoidEntityGoal<Player>(this, Player.class, 10.0F, 1.0D, 1.35D) {
            @Override
            public boolean canUse() {
                Player nearby = level().getNearestPlayer(HumanNpcEntity.this, 10.0D);
                return getPersonality().avoidsMonsters() && nearby != null
                        && isPlayerArmed(nearby) && super.canUse();
            }
        });
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.8D));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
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
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("HeightScale")) this.entityData.set(HEIGHT_SCALE, tag.getFloat("HeightScale"));
        if (tag.contains("AppearanceSeed")) this.entityData.set(APPEARANCE_SEED, tag.getInt("AppearanceSeed"));
        if (tag.contains("Gender")) this.entityData.set(GENDER, tag.getInt("Gender"));
        if (tag.contains("Personality")) this.entityData.set(PERSONALITY, tag.getByte("Personality"));
        this.applyPersonalityAttributes();
        this.refreshDimensions();
    }
}
