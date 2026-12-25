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
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;
import java.util.EnumSet;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.util.Mth;
import ru.huhumn.population.UrbanPopulationManager;

import java.util.Comparator;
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
    private static final int MAX_SOCIAL_CONTACTS = 8;
    private static final int MAX_LOCAL_BRAWL_RESPONDERS = 3;
    private static final long SOCIAL_SCAN_INTERVAL = 100L;
    // Acquaintances naturally fade if two civilians have not met for seven in-game days.
    private static final long SOCIAL_MEMORY_RETENTION_TICKS = 24000L * 7L;
    private static final long ROBBERY_COOLDOWN_TICKS = 600L;
    private static final double SOCIAL_SCAN_RADIUS = 10.0D;

    private static final EntityDataAccessor<Float> HEIGHT_SCALE =
            SynchedEntityData.defineId(HumanNpcEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> APPEARANCE_SEED =
            SynchedEntityData.defineId(HumanNpcEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> GENDER =
            SynchedEntityData.defineId(HumanNpcEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Byte> PERSONALITY =
            SynchedEntityData.defineId(HumanNpcEntity.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Float> HIT_DIRECTION =
            SynchedEntityData.defineId(HumanNpcEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> HIT_STRENGTH =
            SynchedEntityData.defineId(HumanNpcEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> KNOCKDOWN_TICKS =
            SynchedEntityData.defineId(HumanNpcEntity.class, EntityDataSerializers.INT);

    private static final int MAX_KNOCKDOWN_TICKS = 70;

    // Insertion order is deliberately used: the oldest remembered player is evicted first.
    private final Map<UUID, PlayerMemory> playerMemories = new LinkedHashMap<>();
    // Bounded acquaintance memory: civilians remember a small number of nearby residents.
    private final Map<UUID, SocialMemory> socialMemories = new LinkedHashMap<>();
    private long lastSocialApproachTick = Long.MIN_VALUE;
    private long angryUntilGameTime = 0L;
    private long witnessSprintUntilGameTime = Long.MIN_VALUE;
    private UUID followingPlayer;
    private long followUntilGameTime = Long.MIN_VALUE;
    private long deathShockUntilGameTime = Long.MIN_VALUE;
    private Vec3 deathShockPosition = Vec3.ZERO;
    // Ambient city passers-by are managed separately from hand-placed persistent NPCs.
    private boolean ambientPopulation;

    // Short-lived social activities are transient; the relationship memory itself persists.
    private UUID socialWalkPartner;
    private long socialWalkUntilGameTime = Long.MIN_VALUE;
    private Vec3 socialWalkDestination = Vec3.ZERO;
    private UUID socialConversationPartner;
    private long socialConversationUntilGameTime = Long.MIN_VALUE;

    private static final long FOLLOW_DURATION_TICKS = 2400L;
    private static final double FOLLOW_MAX_DISTANCE_SQR = 4096.0D;

    public HumanNpcEntity(EntityType<? extends HumanNpcEntity> type, Level level) {
        super(type, level);
        if (!level.isClientSide) {
            // Civilians are persistent world inhabitants; they should not vanish when players travel away.
            setPersistenceRequired();
            generateIdentity();
            applyPersonalityAttributes();
        }
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 20.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.25D)
                .add(Attributes.FOLLOW_RANGE, 24.0D)
                .add(Attributes.ATTACK_DAMAGE, 3.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 0.25D);
    }

    @Override
    protected void registerGoals() {
        // A knockdown temporarily owns movement before panic, avoidance or combat can resume.
        this.goalSelector.addGoal(0, new KnockdownGoal());
        // Civilians normally panic when hurt. A deliberate counterattack interrupts panic instead of
        // making the NPC run away and attack at the same time.
        this.goalSelector.addGoal(0, new PanicGoal(this, 1.50D) {
            @Override
            public boolean canUse() {
                return !isRetaliating() && super.canUse();
            }

            @Override
            public boolean canContinueToUse() {
                return !isRetaliating() && super.canContinueToUse();
            }

            @Override
            public void start() {
                super.start();
                setSprinting(true);
            }

            @Override
            public void tick() {
                super.tick();
                setSprinting(true);
            }

            @Override
            public void stop() {
                super.stop();
                setSprinting(false);
            }
        });
        this.goalSelector.addGoal(1, new AvoidEntityGoal<Monster>(this, Monster.class, 8.0F, 1.25D, 1.55D) {
            @Override
            public boolean canUse() {
                return !isRetaliating() && getPersonality().avoidsMonsters() && super.canUse();
            }

            @Override
            public boolean canContinueToUse() {
                return !isRetaliating() && getPersonality().avoidsMonsters() && super.canContinueToUse();
            }

            @Override
            public void start() {
                super.start();
                setSprinting(true);
            }

            @Override
            public void tick() {
                super.tick();
                setSprinting(true);
            }

            @Override
            public void stop() {
                super.stop();
                setSprinting(false);
            }
        });
        this.goalSelector.addGoal(3, new NpcCombatGoal());
        // A civilian briefly freezes and looks toward a familiar resident's death scene.
        // This yields to all danger responses and combat, but interrupts casual movement.
        this.goalSelector.addGoal(4, new DeathShockGoal());
        // A civilian may accompany a trusted player, but this goal yields to panic, threats and combat.
        this.goalSelector.addGoal(5, new FollowPlayerGoal());
        this.goalSelector.addGoal(2, new AvoidEntityGoal<Player>(this, Player.class, 10.0F,
                1.30D, 1.60D,
                entity -> entity instanceof Player target && shouldAvoidPlayer(target)) {
            @Override
            public boolean canUse() {
                return !isRetaliating() && super.canUse();
            }

            @Override
            public boolean canContinueToUse() {
                return !isRetaliating() && super.canContinueToUse();
            }

            @Override
            public void start() {
                super.start();
                setSprinting(true);
            }

            @Override
            public void tick() {
                super.tick();
                setSprinting(true);
            }

            @Override
            public void stop() {
                super.stop();
                setSprinting(false);
            }
        });
        // Social activities are lower priority than danger, combat, and player follow behaviour.
        this.goalSelector.addGoal(6, new SocialConversationPartnerGoal());
        this.goalSelector.addGoal(6, new SocialWalkGoal());
        this.goalSelector.addGoal(7, new ApproachAcquaintanceGoal());
        // Casual movement starts only inside each personality's established activity window.
        this.goalSelector.addGoal(8, new WaterAvoidingRandomStrollGoal(this, 0.8D) {
            @Override
            public boolean canUse() {
                return HumanNpcEntity.this.isWithinDailyActivityWindow() && super.canUse();
            }
        });
        this.goalSelector.addGoal(9, new LookAtPlayerGoal(this, HumanNpcEntity.class, 7.0F));
        this.goalSelector.addGoal(10, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(11, new RandomLookAroundGoal(this));
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide || !isAlive()) {
            return;
        }

        // Ambient passers-by are temporary population, not permanent world entities. Keep them
        // while any player is nearby and remove them when the area unloads from human activity.
        if (ambientPopulation && tickCount % 100 == 0
                && UrbanPopulationManager.shouldDespawnAmbient(this)) {
            discard();
            return;
        }

        // A prone civilian cannot move, sprint or keep running its social scans. Knockdown time is
        // synchronized so clients render the same recovery window without predicting it locally.
        int downedTicks = entityData.get(KNOCKDOWN_TICKS);
        if (downedTicks > 0) {
            int remaining = downedTicks - 1;
            entityData.set(KNOCKDOWN_TICKS, remaining);
            getNavigation().stop();
            setSprinting(false);
            if (remaining <= 0) {
                setPose(isInWaterOrBubble() ? Pose.SWIMMING : Pose.STANDING);
                playSound(SoundEvents.VILLAGER_HURT, 0.65F, 1.15F);
            } else if (getPose() != Pose.SWIMMING) {
                setPose(Pose.SWIMMING);
            }
            return;
        }

        // Stagger scans by entity UUID to avoid making every civilian query its surroundings on the same tick.
        long stagger = Math.floorMod(getUUID().getLeastSignificantBits(), SOCIAL_SCAN_INTERVAL);
        if (followingPlayer != null) {
            Player followTarget = findFollowingPlayer();
            if (level().getGameTime() >= followUntilGameTime || followTarget == null
                    || !followTarget.isAlive() || distanceToSqr(followTarget) > FOLLOW_MAX_DISTANCE_SQR) {
                followingPlayer = null;
                followUntilGameTime = Long.MIN_VALUE;
                getNavigation().stop();
                if (!isRetaliating()) setSprinting(false);
            }
        }

        if (witnessSprintUntilGameTime != Long.MIN_VALUE) {
            if (level().getGameTime() >= witnessSprintUntilGameTime || getNavigation().isDone()) {
                witnessSprintUntilGameTime = Long.MIN_VALUE;
                if (!isRetaliating()) setSprinting(false);
            } else {
                setSprinting(true);
            }
        }

        if (Math.floorMod(level().getGameTime() + stagger, SOCIAL_SCAN_INTERVAL) == 0L) {
            pruneSocialMemories();
            updateNearbyAcquaintances();
        }
    }

    /**
     * Forget residents that have not been seen for a full in-game week.
     * This keeps old UUIDs from occupying the small acquaintance list forever,
     * while allowing frequently encountered friends to remain familiar.
     */
    private void pruneSocialMemories() {
        long now = level().getGameTime();
        socialMemories.entrySet().removeIf(entry -> {
            SocialMemory memory = entry.getValue();
            if (memory.grief > 0 && memory.lastDeathWitnessedGameTime >= 0L) {
                long elapsedDays = (now - memory.lastDeathWitnessedGameTime) / 24000L;
                if (elapsedDays > 0L) {
                    memory.grief = clamp(memory.grief - (int) Math.min(100L, elapsedDays * 12L), 0, 100);
                    memory.lastDeathWitnessedGameTime += elapsedDays * 24000L;
                }
            }
            long lastSeen = memory.lastSeenGameTime;
            return lastSeen < 0L || now - lastSeen > SOCIAL_MEMORY_RETENTION_TICKS;
        });
    }

    private void updateNearbyAcquaintances() {
        java.util.List<HumanNpcEntity> nearby = level().getEntitiesOfClass(
                HumanNpcEntity.class,
                getBoundingBox().inflate(SOCIAL_SCAN_RADIUS),
                other -> other != this && other.isAlive() && hasLineOfSight(other)
                        && getUUID().compareTo(other.getUUID()) < 0
        );

        nearby.sort(Comparator.comparingDouble(this::distanceToSqr));
        int processed = 0;
        for (HumanNpcEntity other : nearby) {
            if (processed >= 3) {
                break;
            }
            rememberAcquaintance(other);
            other.rememberAcquaintance(this);
            processed++;
        }
    }

    private void rememberAcquaintance(HumanNpcEntity other) {
        SocialMemory memory = socialMemoryFor(other.getUUID());
        long now = level().getGameTime();
        // Count a new encounter only after a meaningful absence, not on every periodic scan.
        if (memory.lastSeenGameTime < 0L || now - memory.lastSeenGameTime >= 600L) {
            memory.encounters = Math.min(999, memory.encounters + 1);
        }
        memory.familiarity = clamp(memory.familiarity + familiarityGain(other), 0, 100);
        memory.lastSeenGameTime = now;
    }

    private int familiarityGain(HumanNpcEntity other) {
        if (getPersonality() == NpcPersonality.FRIENDLY || getPersonality() == NpcPersonality.CURIOUS
                || other.getPersonality() == NpcPersonality.FRIENDLY
                || other.getPersonality() == NpcPersonality.CURIOUS) {
            return 2;
        }
        if (getPersonality() == NpcPersonality.NERVOUS || other.getPersonality() == NpcPersonality.NERVOUS) {
            return 1;
        }
        return 1;
    }

    private SocialMemory socialMemoryFor(UUID npcId) {
        SocialMemory memory = this.socialMemories.remove(npcId);
        if (memory == null) {
            memory = new SocialMemory();
        }
        this.socialMemories.put(npcId, memory);
        while (this.socialMemories.size() > MAX_SOCIAL_CONTACTS) {
            Iterator<UUID> iterator = this.socialMemories.keySet().iterator();
            if (iterator.hasNext()) {
                iterator.next();
                iterator.remove();
            }
        }
        return memory;
    }

    private boolean isAvailableForSocializing() {
        long now = level().getGameTime();
        return isAlive() && !isRemoved() && isWithinDailyActivityWindow()
                && getTarget() == null && !isRetaliating() && !isKnockedDown()
                && followingPlayer == null
                && witnessSprintUntilGameTime <= now
                && (socialConversationPartner == null || socialConversationUntilGameTime <= now)
                && (socialWalkPartner == null || socialWalkUntilGameTime <= now);
    }

    private HumanNpcEntity findSocialPartner(UUID partnerId, double radius) {
        if (partnerId == null) return null;
        return level().getEntitiesOfClass(
                        HumanNpcEntity.class,
                        getBoundingBox().inflate(radius),
                        candidate -> candidate != this && candidate.isAlive()
                                && candidate.getUUID().equals(partnerId))
                .stream().findFirst().orElse(null);
    }

    private int beginSocialConversation(HumanNpcEntity other) {
        SocialMemory ownMemory = socialMemoryFor(other.getUUID());
        SocialMemory otherMemory = other.socialMemoryFor(getUUID());
        int rapport = (ownMemory.rapport + otherMemory.rapport) / 2;

        int topic;
        if (rapport <= -18 || (getPersonality() == NpcPersonality.BOLD
                && other.getPersonality() == NpcPersonality.BOLD && random.nextFloat() < 0.12F)) {
            topic = 5; // disagreement
        } else if (rapport >= 22 && random.nextFloat() < 0.58F) {
            topic = 4; // friendly exchange
        } else {
            topic = random.nextInt(4); // weather, city, news, or plans
        }

        long now = level().getGameTime();
        socialConversationPartner = other.getUUID();
        socialConversationUntilGameTime = now + 100L;
        other.socialConversationPartner = getUUID();
        other.socialConversationUntilGameTime = now + 100L;
        lastSocialApproachTick = now;
        other.lastSocialApproachTick = now;

        broadcastSocialDialogueLine(this, other, topic, false);
        return topic;
    }

    private void broadcastSocialDialogueLine(HumanNpcEntity speaker, HumanNpcEntity listener,
                                             int topic, boolean reply) {
        String subject = switch (topic) {
            case 0 -> "weather";
            case 1 -> "city";
            case 2 -> "news";
            case 3 -> "plans";
            case 4 -> "friends";
            default -> "argument";
        };
        Component line = Component.translatable(
                "event.huhumn.social_" + subject + (reply ? "_reply" : ""),
                speaker.getNpcName(), listener.getNpcName()
        );
        double radiusSquared = 24.0D * 24.0D;
        for (Player nearbyPlayer : level().players()) {
            if (nearbyPlayer.distanceToSqr(speaker) <= radiusSquared
                    || nearbyPlayer.distanceToSqr(listener) <= radiusSquared) {
                nearbyPlayer.sendSystemMessage(line);
            }
        }
    }

    private void completeSocialConversation(HumanNpcEntity other, int topic) {
        if (other == null || !other.isAlive()) return;
        long now = level().getGameTime();
        SocialMemory ownMemory = socialMemoryFor(other.getUUID());
        SocialMemory otherMemory = other.socialMemoryFor(getUUID());

        int rapportChange = switch (topic) {
            case 4 -> 6;
            case 5 -> -9;
            default -> 2;
        };
        ownMemory.rapport = clamp(ownMemory.rapport + rapportChange, -100, 100);
        otherMemory.rapport = clamp(otherMemory.rapport + rapportChange, -100, 100);
        ownMemory.familiarity = clamp(ownMemory.familiarity + 1, 0, 100);
        otherMemory.familiarity = clamp(otherMemory.familiarity + 1, 0, 100);
        ownMemory.lastConversationGameTime = now;
        otherMemory.lastConversationGameTime = now;

        socialConversationPartner = null;
        socialConversationUntilGameTime = Long.MIN_VALUE;
        other.socialConversationPartner = null;
        other.socialConversationUntilGameTime = Long.MIN_VALUE;

        // Friends are more likely to take a short stroll together; arguments never force melee combat.
        float strollChance = topic == 4 ? 0.62F : topic == 5 ? 0.0F : 0.28F;
        if (strollChance > 0.0F && random.nextFloat() < strollChance
                && isWithinDailyActivityWindow() && other.isWithinDailyActivityWindow()) {
            startSocialWalk(other);
        }
    }

    private void startSocialWalk(HumanNpcEntity other) {
        if (other == null || !other.isAlive() || getTarget() != null || other.getTarget() != null
                || isRetaliating() || other.isRetaliating() || isKnockedDown() || other.isKnockedDown()) {
            return;
        }

        long until = level().getGameTime() + 260L + random.nextInt(220);
        Vec3 midpoint = position().add(other.position()).scale(0.5D);
        double angle = random.nextDouble() * (Math.PI * 2.0D);
        Vec3 direction = new Vec3(Math.cos(angle), 0.0D, Math.sin(angle));
        Vec3 side = new Vec3(-direction.z, 0.0D, direction.x);
        Vec3 destination = midpoint.add(direction.scale(7.0D + random.nextDouble() * 4.0D));

        socialWalkPartner = other.getUUID();
        socialWalkUntilGameTime = until;
        socialWalkDestination = destination.add(side.scale(-1.25D));
        other.socialWalkPartner = getUUID();
        other.socialWalkUntilGameTime = until;
        other.socialWalkDestination = destination.add(side.scale(1.25D));

        // Up to two additional familiar residents can join, for a group maximum of four.
        java.util.List<HumanNpcEntity> extras = level().getEntitiesOfClass(
                HumanNpcEntity.class,
                getBoundingBox().inflate(9.0D),
                candidate -> candidate != this && candidate != other
                        && candidate.isAvailableForSocializing()
                        && candidate.distanceToSqr(midpoint.x, midpoint.y, midpoint.z) <= 144.0D
        );
        extras.sort(Comparator.comparingDouble(candidate ->
                candidate.distanceToSqr(midpoint.x, midpoint.y, midpoint.z)));
        int joined = 0;
        for (HumanNpcEntity candidate : extras) {
            if (joined >= 2) break;
            SocialMemory memory = socialMemories.get(candidate.getUUID());
            SocialMemory reverseMemory = other.socialMemories.get(candidate.getUUID());
            boolean knownByBoth = memory != null && reverseMemory != null
                    && memory.familiarity >= 20 && reverseMemory.familiarity >= 15
                    && memory.rapport > -25 && reverseMemory.rapport > -25;
            if (!knownByBoth) continue;

            candidate.socialWalkPartner = getUUID();
            candidate.socialWalkUntilGameTime = until;
            candidate.socialWalkDestination = destination.add(side.scale(joined * 2.8D));
            joined++;
        }
    }

    private void notifyNearbyWitnesses(Player player) {
        if (level().isClientSide || player == null) return;
        java.util.List<HumanNpcEntity> witnesses = level().getEntitiesOfClass(
                HumanNpcEntity.class,
                getBoundingBox().inflate(12.0D),
                witness -> witness != this && witness.isAlive()
                        && witness.hasLineOfSight(this)
                        && witness.hasLineOfSight(player)
                        && witness.distanceToSqr(player) <= 144.0D
        );
        witnesses.sort(Comparator.comparingDouble(this::distanceToSqr));

        // Keep a small but noticeable group response. Count existing responders so repeated
        // hits cannot recruit an unlimited crowd into the same local brawl.
        long now = level().getGameTime();
        int activeResponders = level().getEntitiesOfClass(
                HumanNpcEntity.class,
                getBoundingBox().inflate(12.0D),
                other -> other != this && other.isAlive() && other.getTarget() == player
                        && other.angryUntilGameTime > now
        ).size();
        int remainingResponseSlots = Math.max(0, MAX_LOCAL_BRAWL_RESPONDERS - activeResponders);

        for (HumanNpcEntity witness : witnesses) {
            if (witness.getTarget() == player && witness.angryUntilGameTime > now) {
                continue;
            }
            boolean joinedFight = witness.rememberWitnessedCrime(player, this, remainingResponseSlots > 0);
            if (joinedFight) {
                remainingResponseSlots--;
            }
        }
    }

    private boolean rememberWitnessedCrime(Player player, HumanNpcEntity victim, boolean mayJoinFight) {
        PlayerMemory memory = memoryFor(player.getUUID());
        memory.trust = clamp(memory.trust - 12, -100, 100);
        memory.fear = clamp(memory.fear + 22, 0, 100);
        memory.encounters = Math.max(1, memory.encounters);

        SocialMemory victimMemory = victim == null ? null : socialMemories.get(victim.getUUID());
        int familiarity = victimMemory == null ? 0 : victimMemory.familiarity;
        float interventionChance = switch (getPersonality()) {
            case BOLD -> 0.72F;
            case CALM -> 0.26F;
            case CURIOUS -> 0.20F;
            case FRIENDLY -> 0.10F;
            case LAZY -> 0.08F;
            case NERVOUS -> 0.03F;
        };
        // Familiarity creates a believable reason to take a risk for another civilian.
        interventionChance = Math.min(0.92F, interventionChance + familiarity * 0.010F);

        if (mayJoinFight && random.nextFloat() < interventionChance) {
            angryUntilGameTime = level().getGameTime() + 180L;
            setTarget(player);
            setLastHurtByPlayer(player);
            setSprinting(false);
            return true;
        }

        if (getPersonality() == NpcPersonality.NERVOUS
                || getPersonality() == NpcPersonality.FRIENDLY
                || memory.fear >= 55) {
            Vec3 away = position().subtract(player.position());
            if (away.lengthSqr() < 1.0E-4D) {
                away = new Vec3(random.nextBoolean() ? 1.0D : -1.0D, 0.0D,
                        random.nextBoolean() ? 1.0D : -1.0D);
            }
            Vec3 destination = position().add(away.normalize().scale(12.0D));
            getNavigation().moveTo(destination.x, destination.y, destination.z, 1.55D);
            setSprinting(true);
            witnessSprintUntilGameTime = level().getGameTime() + 100L;
        }
        return false;
    }

    /**
     * Records and reacts to a nearby civilian's death. Familiarity makes the loss matter more;
     * the reaction itself is bounded and never overrides panic, avoidance or an active fight.
     * @return true only when this witness newly joins the attacker's fight.
     */
    public boolean witnessNpcDeath(HumanNpcEntity deceased, Player attacker,
                                   boolean mayJoinFight, boolean maySpeak) {
        if (level().isClientSide || !isAlive() || deceased == null || deceased == this) return false;

        long now = level().getGameTime();
        SocialMemory acquaintance = socialMemories.get(deceased.getUUID());
        int familiarity = acquaintance == null ? 0 : acquaintance.familiarity;
        if (acquaintance != null) {
            SocialMemory memory = socialMemoryFor(deceased.getUUID());
            int griefGain = familiarity >= 60 ? 45 : familiarity >= 30 ? 30 : familiarity >= 10 ? 18 : 8;
            memory.grief = clamp(memory.grief + griefGain, 0, 100);
            memory.lastDeathWitnessedGameTime = now;
            memory.lastDeathName = deceased.getNpcName();
            memory.lastSeenGameTime = now;
        }

        // Every witness remembers the specific killing, not just a generic fear of the player.
        // This is bounded by the existing per-NPC player-memory cap and persists across reloads.
        if (attacker != null) {
            PlayerMemory criminalMemory = memoryFor(attacker.getUUID());
            criminalMemory.trust = clamp(criminalMemory.trust - 55, -100, 100);
            criminalMemory.fear = clamp(criminalMemory.fear + 65, 0, 100);
            criminalMemory.encounters = Math.max(1, criminalMemory.encounters);
            criminalMemory.lastMurderedNpcName = deceased.getNpcName();
            criminalMemory.lastMurderWitnessedGameTime = now;
        }

        if (maySpeak) {
            broadcastDeathReaction(deceased, attacker, familiarity);
        }

        // A civilian already confronting this attacker was counted by the local response cap.
        // Do not stop its active combat navigation when the death event follows the damage event.
        if (attacker != null && getTarget() == attacker && isRetaliating()) {
            return false;
        }

        float interventionChance = switch (getPersonality()) {
            case BOLD -> 0.72F;
            case CALM -> 0.26F;
            case CURIOUS -> 0.20F;
            case FRIENDLY -> 0.10F;
            case LAZY -> 0.08F;
            case NERVOUS -> 0.03F;
        };
        interventionChance = Math.min(0.92F, interventionChance + familiarity * 0.010F);
        if (attacker != null && mayJoinFight && getTarget() != attacker
                && random.nextFloat() < interventionChance) {
            angryUntilGameTime = now + 180L;
            setTarget(attacker);
            setLastHurtByPlayer(attacker);
            playSound(SoundEvents.VILLAGER_NO, 0.9F, 0.72F + random.nextFloat() * 0.12F);
            return true;
        }

        if (getPersonality() == NpcPersonality.NERVOUS || getPersonality() == NpcPersonality.FRIENDLY) {
            Vec3 danger = attacker == null ? deceased.position() : attacker.position();
            Vec3 away = position().subtract(danger);
            if (away.lengthSqr() < 1.0E-4D) {
                away = new Vec3(random.nextBoolean() ? 1.0D : -1.0D, 0.0D,
                        random.nextBoolean() ? 1.0D : -1.0D);
            }
            Vec3 destination = position().add(away.normalize().scale(10.0D + random.nextInt(5)));
            getNavigation().moveTo(destination.x, destination.y, destination.z, 1.5D);
            witnessSprintUntilGameTime = now + 100L;
            deathShockUntilGameTime = Long.MIN_VALUE;
            setSprinting(true);
            playSound(SoundEvents.VILLAGER_HURT, 0.85F, 0.72F + random.nextFloat() * 0.18F);
        } else {
            deathShockPosition = deceased.position();
            long shockDuration = Math.min(120L, 45L + familiarity);
            deathShockUntilGameTime = now + shockDuration;
            getNavigation().stop();
            setSprinting(false);
            playSound(familiarity >= 20 ? SoundEvents.VILLAGER_HURT : SoundEvents.VILLAGER_NO,
                    0.7F, 0.78F + random.nextFloat() * 0.18F);
        }
        return false;
    }

    private void broadcastDeathReaction(HumanNpcEntity deceased, Player attacker, int familiarity) {
        NpcPersonality personality = getPersonality();
        Component reaction;
        if (attacker != null && (personality == NpcPersonality.BOLD || familiarity >= 45)) {
            reaction = Component.translatable("event.huhumn.death_accuse",
                    getNpcName(), deceased.getNpcName());
        } else if (familiarity >= 20) {
            reaction = Component.translatable("event.huhumn.death_grief",
                    getNpcName(), deceased.getNpcName());
        } else if (personality == NpcPersonality.NERVOUS
                || personality == NpcPersonality.FRIENDLY) {
            reaction = Component.translatable("event.huhumn.death_panic", getNpcName());
        } else {
            reaction = Component.translatable("event.huhumn.death_shock",
                    getNpcName(), deceased.getNpcName());
        }

        // Deliver a single, localized line to nearby players; the event handler caps this at
        // two speakers per fatality so a large crowd does not flood the chat.
        for (Player nearbyPlayer : level().players()) {
            if (nearbyPlayer.distanceToSqr(this) <= 24.0D * 24.0D) {
                nearbyPlayer.sendSystemMessage(reaction);
            }
        }
    }

    private boolean isRetaliating() {
        return level().getGameTime() < angryUntilGameTime && getTarget() instanceof Player;
    }

    public boolean isActivelyFighting(Player player) {
        return player != null && isAlive() && getTarget() == player && isRetaliating();
    }

    public void performTalk(Player player) {
        mobInteract(player, InteractionHand.MAIN_HAND);
    }

    /**
     * Toggles a short escort request. Civilians only accept after a friendly interaction
     * has built enough trust; fearful or busy residents can refuse.
     */
    public void requestFollow(Player player) {
        if (level().isClientSide || !isAlive() || player == null) return;

        if (player.getUUID().equals(followingPlayer)) {
            followingPlayer = null;
            followUntilGameTime = Long.MIN_VALUE;
            getNavigation().stop();
            if (!isRetaliating()) setSprinting(false);
            player.sendSystemMessage(Component.translatable("interaction.huhumn.follow_stopped", getNpcName()));
            player.playSound(SoundEvents.VILLAGER_YES, 0.65F, 0.95F);
            return;
        }

        if (followingPlayer != null) {
            player.sendSystemMessage(Component.translatable("interaction.huhumn.follow_busy", getNpcName()));
            return;
        }

        PlayerMemory memory = memoryFor(player.getUUID());
        int requiredTrust = switch (getPersonality()) {
            case FRIENDLY -> 0;
            case CURIOUS -> 5;
            case CALM -> 10;
            case BOLD -> 15;
            case NERVOUS -> 20;
            case LAZY -> 25;
        };
        if (memory.encounters <= 0 || memory.trust < requiredTrust || memory.fear >= 45) {
            player.sendSystemMessage(Component.translatable("interaction.huhumn.follow_declined", getNpcName()));
            player.playSound(SoundEvents.VILLAGER_NO, 0.65F, 0.9F);
            return;
        }

        followingPlayer = player.getUUID();
        followUntilGameTime = level().getGameTime() + FOLLOW_DURATION_TICKS;
        player.sendSystemMessage(Component.translatable("interaction.huhumn.follow_started", getNpcName()));
        player.playSound(SoundEvents.VILLAGER_YES, 0.75F, 1.1F);
    }

    private Player findFollowingPlayer() {
        if (followingPlayer == null) return null;
        return level().getEntitiesOfClass(Player.class, getBoundingBox().inflate(64.0D),
                        player -> player.getUUID().equals(followingPlayer))
                .stream().findFirst().orElse(null);
    }

    public void provoke(Player player) {
        if (level().isClientSide || !isAlive()) return;
        PlayerMemory memory = memoryFor(player.getUUID());
        memory.trust = clamp(memory.trust - 30, -100, 100);
        memory.fear = clamp(memory.fear + 20, 0, 100);
        memory.encounters = Math.max(1, memory.encounters);
        angryUntilGameTime = level().getGameTime() + 240L;
        setTarget(player);
        setLastHurtByPlayer(player);
        player.sendSystemMessage(Component.translatable("interaction.huhumn.provoke", getNpcName()));
        player.playSound(SoundEvents.VILLAGER_NO, 0.8F, 0.75F);
        notifyNearbyWitnesses(player);
    }

    public void attemptRobbery(Player player) {
        if (level().isClientSide || !isAlive()) return;
        PlayerMemory memory = memoryFor(player.getUUID());
        long now = level().getGameTime();
        if (memory.lastRobberyTick != Long.MIN_VALUE
                && now - memory.lastRobberyTick < ROBBERY_COOLDOWN_TICKS) {
            long remainingSeconds = (ROBBERY_COOLDOWN_TICKS - (now - memory.lastRobberyTick) + 19L) / 20L;
            player.sendSystemMessage(Component.translatable("interaction.huhumn.rob_cooldown", remainingSeconds));
            return;
        }
        // Both successful and failed attempts start the cooldown to prevent key-spam and emerald farming.
        memory.lastRobberyTick = now;
        int intimidation = memory.fear + (isPlayerArmed(player) ? 25 : 0);
        int resistance = switch (getPersonality()) {
            case NERVOUS -> 10;
            case FRIENDLY -> 25;
            case LAZY -> 20;
            case CALM -> 35;
            case CURIOUS -> 30;
            case BOLD -> 65;
        };
        boolean givesIn = intimidation + random.nextInt(41) >= resistance + 25;
        memory.trust = clamp(memory.trust - 35, -100, 100);
        memory.fear = clamp(memory.fear + (givesIn ? 18 : 30), 0, 100);
        memory.encounters = Math.max(1, memory.encounters);

        if (givesIn) {
            int emeralds = 1 + random.nextInt(3);
            ItemStack payment = new ItemStack(Items.EMERALD, emeralds);
            if (!player.getInventory().add(payment)) {
                player.drop(payment, false);
            }
            player.sendSystemMessage(Component.translatable("interaction.huhumn.rob_success", getNpcName(), emeralds));
            player.playSound(SoundEvents.VILLAGER_YES, 0.8F, 0.8F);
            notifyNearbyWitnesses(player);
            double dx = getX() - player.getX();
            double dz = getZ() - player.getZ();
            double length = Math.max(0.001D, Math.sqrt(dx * dx + dz * dz));
            getNavigation().moveTo(getX() + dx / length * 8.0D, getY(), getZ() + dz / length * 8.0D, 1.15D);
            setTarget(null);
        } else {
            player.sendSystemMessage(Component.translatable("interaction.huhumn.rob_fail", getNpcName()));
            player.playSound(SoundEvents.VILLAGER_NO, 0.8F, 0.65F);
            // The robbery already applied its relationship penalty above. Retaliate directly
            // instead of calling provoke(), which would penalize trust/fear and notify witnesses twice.
            angryUntilGameTime = now + 240L;
            setTarget(player);
            setLastHurtByPlayer(player);
            notifyNearbyWitnesses(player);
        }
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
        player.sendSystemMessage(Component.literal(npcName + ": ").append(dialogueFor(memory, firstMeeting, armed)));
        return InteractionResult.CONSUME;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean damaged = super.hurt(source, amount);
        Player attacker = getPlayerAttacker(source);
        if (damaged && !level().isClientSide) {
            tryKnockDown(amount, attacker);
            if (source.getEntity() != null) {
                double dx = source.getEntity().getX() - getX();
                double dz = source.getEntity().getZ() - getZ();
                float incomingYaw = (float) (Math.atan2(dz, dx) * (180.0D / Math.PI));
                entityData.set(HIT_DIRECTION, Mth.wrapDegrees(incomingYaw - getYRot()));
            }
            entityData.set(HIT_STRENGTH, Mth.clamp(amount / 8.0F, 0.25F, 1.0F));
        }
        if (damaged && !level().isClientSide && attacker != null) {
            PlayerMemory memory = memoryFor(attacker.getUUID());
            int impact = Math.max(12, (int) Math.ceil(amount * 5.0F));
            memory.trust = clamp(memory.trust - impact, -100, 100);
            memory.fear = clamp(memory.fear + Math.max(20, (int) Math.ceil(amount * 7.0F)), 0, 100);
            memory.encounters = Math.max(1, memory.encounters);

            // Bold civilians sometimes fight back when directly assaulted; most still flee or panic.
            float counterattackChance = switch (getPersonality()) {
                case BOLD -> 0.75F;
                case CALM -> 0.18F;
                case CURIOUS -> 0.12F;
                default -> 0.0F;
            };
            if (counterattackChance > 0.0F && random.nextFloat() < counterattackChance) {
                angryUntilGameTime = level().getGameTime() + 160L;
                setTarget(attacker);
                setLastHurtByPlayer(attacker);
            }
            notifyNearbyWitnesses(attacker);
        }
        return damaged;
    }

    /**
     * Heavy hits can briefly put a civilian on the ground. This is a living-entity pose/state,
     * not a fake death or replacement entity, so death/ragdoll mods still receive the normal
     * LivingDeathEvent and original entity when the civilian actually dies.
     */
    private void tryKnockDown(float amount, Player attacker) {
        if (isDeadOrDying() || isInWaterOrBubble() || !onGround()) return;

        float chance;
        if (amount >= 8.0F) {
            chance = 0.88F;
        } else if (amount >= 6.0F) {
            chance = 0.60F;
        } else if (amount >= 4.0F) {
            chance = 0.30F;
        } else if (amount >= 3.0F) {
            chance = 0.12F;
        } else {
            return;
        }

        if (attacker != null) {
            if (attacker.isSprinting()) chance += 0.12F;
            if (attacker.fallDistance > 0.0F && !attacker.onGround()) chance += 0.12F;
            if (attacker.getMainHandItem().getItem() instanceof AxeItem) chance += 0.08F;
        }

        // Once down, another heavy hit can extend the recovery window slightly, never indefinitely.
        if (random.nextFloat() < Math.min(0.98F, chance)) {
            int duration = 34 + random.nextInt(25);
            int current = entityData.get(KNOCKDOWN_TICKS);
            entityData.set(KNOCKDOWN_TICKS, Math.min(MAX_KNOCKDOWN_TICKS, Math.max(current, duration)));
            setPose(Pose.SWIMMING);
            getNavigation().stop();
            setSprinting(false);
            playSound(SoundEvents.PLAYER_HURT, 0.75F, 0.62F + random.nextFloat() * 0.16F);
        }
    }

    public boolean isKnockedDown() {
        return entityData.get(KNOCKDOWN_TICKS) > 0;
    }

    /** Remaining get-up time, synchronized to the client for a stable prone pose. */
    public int getKnockdownTicks() {
        return entityData.get(KNOCKDOWN_TICKS);
    }

    private static Player getPlayerAttacker(DamageSource source) {
        if (source.getEntity() instanceof Player player) {
            return player;
        }
        if (source.getEntity() instanceof Projectile projectile
                && projectile.getOwner() instanceof Player player) {
            return player;
        }
        return null;
    }

    private boolean isWithinDailyActivityWindow() {
        long time = this.level().getDayTime() % 24000L;
        long start;
        long end;
        switch (getPersonality()) {
            case LAZY -> {
                start = 2500L;
                end = 9500L;
            }
            case NERVOUS -> {
                start = 2000L;
                end = 8500L;
            }
            case CURIOUS -> {
                start = 500L;
                end = 14000L;
            }
            case BOLD -> {
                start = 1000L;
                end = 14500L;
            }
            case FRIENDLY -> {
                start = 1000L;
                end = 12500L;
            }
            case CALM -> {
                start = 1500L;
                end = 11500L;
            }
            default -> {
                start = 1000L;
                end = 12000L;
            }
        }
        return time >= start && time < end;
    }

    private boolean shouldAvoidPlayer(Player player) {
        // A direct provocation overrides civilian avoidance for the short retaliation window.
        if (level().getGameTime() < angryUntilGameTime && getTarget() == player) {
            return false;
        }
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

    private Component dialogueFor(PlayerMemory memory, boolean firstMeeting, boolean armed) {
        long now = level().getGameTime();
        if (!memory.lastMurderedNpcName.isBlank()
                && memory.lastMurderWitnessedGameTime != Long.MIN_VALUE
                && now >= memory.lastMurderWitnessedGameTime
                && now - memory.lastMurderWitnessedGameTime <= 72000L) {
            return Component.translatable("dialogue.huhumn.murder_witness",
                    memory.lastMurderedNpcName);
        }
        if (memory.fear >= 65) {
            return Component.translatable(armed
                    ? "dialogue.huhumn.fear_armed"
                    : "dialogue.huhumn.fear_memory");
        }
        if (memory.trust <= -35) {
            return Component.translatable("dialogue.huhumn.distrust");
        }
        SocialMemory rememberedLoss = socialMemories.values().stream()
                .filter(loss -> loss.grief >= 25 && !loss.lastDeathName.isBlank())
                .max(Comparator.comparingInt(loss -> loss.grief))
                .orElse(null);
        if (rememberedLoss != null) {
            return Component.translatable("dialogue.huhumn.grief", rememberedLoss.lastDeathName);
        }
        if (armed) {
            return Component.translatable("dialogue.huhumn.armed." + getPersonality().name().toLowerCase(java.util.Locale.ROOT));
        }
        if (memory.trust >= 35) {
            return Component.translatable("dialogue.huhumn.trust." + getPersonality().name().toLowerCase(java.util.Locale.ROOT));
        }
        if (firstMeeting) {
            return Component.translatable("dialogue.huhumn.first." + getPersonality().name().toLowerCase(java.util.Locale.ROOT));
        }
        return Component.translatable("dialogue.huhumn.repeat." + getPersonality().name().toLowerCase(java.util.Locale.ROOT));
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
        this.entityData.define(HIT_DIRECTION, 0.0F);
        this.entityData.define(HIT_STRENGTH, 0.25F);
        this.entityData.define(KNOCKDOWN_TICKS, 0);
    }

    private void generateIdentity() {
        this.entityData.set(HEIGHT_SCALE, 0.96F + this.random.nextFloat() * 0.08F);
        this.entityData.set(APPEARANCE_SEED, this.random.nextInt());
        this.entityData.set(GENDER, this.random.nextInt(2));
        this.entityData.set(PERSONALITY, (byte) this.random.nextInt(NpcPersonality.values().length));
        setCustomName(Component.literal(NpcNameGenerator.generate(getAppearanceSeed(), isFemale())));
    }

    public float getHeightScale() {
        return this.entityData.get(HEIGHT_SCALE);
    }

    /** Deterministic, subtle body-width variation kept consistent with the rendered model. */
    public float getBodyWidthScale() {
        return NpcAppearance.fromSeed(getAppearanceSeed()).bodyType().widthScale();
    }

    public int getAppearanceSeed() {
        return this.entityData.get(APPEARANCE_SEED);
    }

    public boolean isAmbientPopulation() {
        return ambientPopulation;
    }

    public void setAmbientPopulation(boolean ambientPopulation) {
        if (!level().isClientSide) {
            this.ambientPopulation = ambientPopulation;
        }
    }

    /** Deterministically alternates classic Steve and slim Alex arm geometry. */
    public boolean isSlimArms() {
        return (getAppearanceSeed() & 1) != 0;
    }

    public boolean isFemale() {
        return this.entityData.get(GENDER) == 1;
    }

    public NpcPersonality getPersonality() {
        int id = Byte.toUnsignedInt(this.entityData.get(PERSONALITY));
        return NpcPersonality.byId(id);
    }

    public float getHitDirection() {
        return entityData.get(HIT_DIRECTION);
    }

    public float getHitStrength() {
        return entityData.get(HIT_STRENGTH);
    }


    private CombatStyle combatStyle() {
        return switch (getPersonality()) {
            case BOLD -> new CombatStyle(1.16D, 3, 18, 0.92F);
            case NERVOUS -> new CombatStyle(1.02D, 2, 25, 1.08F);
            case FRIENDLY -> new CombatStyle(0.96D, 4, 28, 1.00F);
            case LAZY -> new CombatStyle(0.90D, 5, 32, 0.84F);
            case CURIOUS -> new CombatStyle(1.05D, 3, 23, 1.12F);
            case CALM -> new CombatStyle(1.00D, 4, 24, 0.96F);
        };
    }

    private record CombatStyle(double movementSpeed, int windupTicks,
                               int cooldownTicks, float soundPitch) { }

    /**
     * A readable, server-authoritative melee loop:
     * approach -> telegraph -> validate range/line of sight -> strike -> recover.
     * The normal LivingEntity hurt animation handles hit reactions on the humanoid model.
     */
    private final class NpcCombatGoal extends Goal {
        private Player target;
        private int windupTicks;
        private int cooldownTicks;
        private int repathDelay;

        private NpcCombatGoal() {
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (!isRetaliating() || !(HumanNpcEntity.this.getTarget() instanceof Player player)
                    || !player.isAlive() || player.isSpectator()) {
                target = null;
                return false;
            }
            target = player;
            return true;
        }

        @Override
        public boolean canContinueToUse() {
            return target != null && target.isAlive() && !target.isSpectator()
                    && HumanNpcEntity.this.getTarget() == target
                    && level().getGameTime() < angryUntilGameTime;
        }

        @Override
        public void start() {
            windupTicks = 0;
            cooldownTicks = 2 + random.nextInt(3);
            repathDelay = 0;
        }

        @Override
        public void tick() {
            if (!canContinueToUse()) return;

            CombatStyle style = combatStyle();
            getLookControl().setLookAt(target, 30.0F, 30.0F);

            // Scale reach gently with the NPC and target hitboxes; do not hit through walls.
            double reach = 2.0D + getBbWidth() * 0.45D + target.getBbWidth() * 0.25D;
            double reachSqr = reach * reach;
            boolean canStrike = distanceToSqr(target) <= reachSqr && hasLineOfSight(target);

            if (!canStrike) {
                windupTicks = 0;
                if (repathDelay-- <= 0 || !getNavigation().isInProgress()) {
                    getNavigation().moveTo(target, style.movementSpeed());
                    repathDelay = 8;
                }
                return;
            }

            getNavigation().stop();
            if (windupTicks > 0) {
                windupTicks--;
                if (windupTicks == 0) {
                    // Recheck at contact time: moving behind cover or out of range cancels the hit.
                    if (canContinueToUse() && hasLineOfSight(target)
                            && distanceToSqr(target) <= reachSqr) {
                        doHurtTarget(target);
                    }
                    cooldownTicks = style.cooldownTicks() + random.nextInt(5);
                }
                return;
            }

            if (cooldownTicks > 0) {
                cooldownTicks--;
                return;
            }

            // Start the visible arm swing before damage is applied, giving the player a reaction window.
            swing(InteractionHand.MAIN_HAND);
            playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 0.55F,
                    style.soundPitch() + random.nextFloat() * 0.10F);
            windupTicks = Math.max(2, style.windupTicks() + random.nextInt(3) - 1);
        }

        @Override
        public void stop() {
            getNavigation().stop();
            setSprinting(false);
            target = null;
            windupTicks = 0;
            cooldownTicks = 0;
            repathDelay = 0;
        }
    }

    private static final class AvoidArmedPlayerGoal extends Goal {
        private final HumanNpcEntity npc;
        private Player threat;

        private AvoidArmedPlayerGoal(HumanNpcEntity npc) {
            this.npc = npc;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            if (!npc.getPersonality().avoidsMonsters()) return false;
            threat = npc.level().getEntitiesOfClass(Player.class, npc.getBoundingBox().inflate(10.0D),
                            HumanNpcEntity::isPlayerArmed)
                    .stream()
                    .min(Comparator.comparingDouble(npc::distanceToSqr))
                    .orElse(null);
            return threat != null;
        }

        @Override
        public boolean canContinueToUse() {
            return threat != null && threat.isAlive() && isPlayerArmed(threat)
                    && npc.distanceToSqr(threat) < 144.0D
                    && npc.getPersonality().avoidsMonsters();
        }

        @Override
        public void tick() {
            if (threat == null) return;
            Vec3 away = npc.position().subtract(threat.position());
            if (away.lengthSqr() < 1.0E-4D) away = new Vec3(1.0D, 0.0D, 0.0D);
            away = away.normalize();
            Vec3 destination = npc.position().add(away.scale(8.0D));
            npc.getNavigation().moveTo(destination.x, destination.y, destination.z, 1.25D);
        }

        @Override
        public void stop() {
            threat = null;
            npc.getNavigation().stop();
        }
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
        // Preserve the vanilla player proportions with only subtle identity-based width and height variation.
        return super.getDimensions(pose).scale(getBodyWidthScale(), getHeightScale());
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
        tag.putInt("KnockdownTicks", entityData.get(KNOCKDOWN_TICKS));
        tag.putBoolean("AmbientPopulation", ambientPopulation);
        if (followingPlayer != null) {
            tag.putUUID("FollowingPlayer", followingPlayer);
            tag.putLong("FollowUntilGameTime", followUntilGameTime);
        }

        ListTag memories = new ListTag();
        for (Map.Entry<UUID, PlayerMemory> entry : this.playerMemories.entrySet()) {
            CompoundTag memoryTag = new CompoundTag();
            memoryTag.putUUID("Player", entry.getKey());
            memoryTag.putInt("Trust", entry.getValue().trust);
            memoryTag.putInt("Fear", entry.getValue().fear);
            memoryTag.putInt("Encounters", entry.getValue().encounters);
            memoryTag.putLong("LastInteractionTick", entry.getValue().lastInteractionTick);
            memoryTag.putLong("LastRobberyTick", entry.getValue().lastRobberyTick);
            memoryTag.putString("LastMurderedNpcName", entry.getValue().lastMurderedNpcName);
            memoryTag.putLong("LastMurderWitnessedGameTime",
                    entry.getValue().lastMurderWitnessedGameTime);
            memories.add(memoryTag);
        }
        tag.put("PlayerMemories", memories);

        ListTag social = new ListTag();
        for (Map.Entry<UUID, SocialMemory> entry : this.socialMemories.entrySet()) {
            CompoundTag socialTag = new CompoundTag();
            socialTag.putUUID("Npc", entry.getKey());
            socialTag.putInt("Familiarity", entry.getValue().familiarity);
            socialTag.putInt("Encounters", entry.getValue().encounters);
            socialTag.putLong("LastSeenGameTime", entry.getValue().lastSeenGameTime);
            socialTag.putInt("Grief", entry.getValue().grief);
            socialTag.putLong("LastDeathWitnessedGameTime", entry.getValue().lastDeathWitnessedGameTime);
            socialTag.putString("LastDeathName", entry.getValue().lastDeathName);
            socialTag.putInt("Rapport", entry.getValue().rapport);
            socialTag.putLong("LastConversationGameTime", entry.getValue().lastConversationGameTime);
            social.add(socialTag);
        }
        tag.put("SocialMemories", social);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("HeightScale")) {
            float savedHeightScale = tag.getFloat("HeightScale");
            if (!Float.isFinite(savedHeightScale)) savedHeightScale = 1.0F;
            this.entityData.set(HEIGHT_SCALE, Mth.clamp(savedHeightScale, 0.92F, 1.08F));
        }
        if (tag.contains("AppearanceSeed")) this.entityData.set(APPEARANCE_SEED, tag.getInt("AppearanceSeed"));
        if (tag.contains("Gender")) this.entityData.set(GENDER, tag.getInt("Gender"));
        if (tag.contains("Personality")) this.entityData.set(PERSONALITY, tag.getByte("Personality"));
        this.ambientPopulation = tag.getBoolean("AmbientPopulation");
        int savedKnockdown = tag.contains("KnockdownTicks")
                ? clamp(tag.getInt("KnockdownTicks"), 0, MAX_KNOCKDOWN_TICKS) : 0;
        this.entityData.set(KNOCKDOWN_TICKS, savedKnockdown);
        if (savedKnockdown > 0) setPose(Pose.SWIMMING);
        if (tag.hasUUID("FollowingPlayer")) {
            followingPlayer = tag.getUUID("FollowingPlayer");
            followUntilGameTime = tag.contains("FollowUntilGameTime")
                    ? tag.getLong("FollowUntilGameTime")
                    : level().getGameTime() + FOLLOW_DURATION_TICKS;
        } else {
            followingPlayer = null;
            followUntilGameTime = Long.MIN_VALUE;
        }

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
                memory.lastRobberyTick = memoryTag.contains("LastRobberyTick")
                        ? memoryTag.getLong("LastRobberyTick") : Long.MIN_VALUE;
                memory.lastMurderedNpcName = memoryTag.getString("LastMurderedNpcName");
                memory.lastMurderWitnessedGameTime = memoryTag.contains("LastMurderWitnessedGameTime")
                        ? memoryTag.getLong("LastMurderWitnessedGameTime") : Long.MIN_VALUE;
                this.playerMemories.put(memoryTag.getUUID("Player"), memory);
                if (this.playerMemories.size() > MAX_REMEMBERED_PLAYERS) {
                    Iterator<UUID> iterator = this.playerMemories.keySet().iterator();
                    iterator.next();
                    iterator.remove();
                }
            }
        }

        this.socialMemories.clear();
        if (tag.contains("SocialMemories", Tag.TAG_LIST)) {
            ListTag social = tag.getList("SocialMemories", Tag.TAG_COMPOUND);
            for (int i = 0; i < social.size(); i++) {
                CompoundTag socialTag = social.getCompound(i);
                if (!socialTag.hasUUID("Npc")) continue;
                SocialMemory memory = new SocialMemory();
                memory.familiarity = clamp(socialTag.getInt("Familiarity"), 0, 100);
                memory.encounters = clamp(socialTag.getInt("Encounters"), 0, 999);
                memory.lastSeenGameTime = socialTag.contains("LastSeenGameTime")
                        ? socialTag.getLong("LastSeenGameTime") : -1L;
                memory.grief = clamp(socialTag.getInt("Grief"), 0, 100);
                memory.lastDeathWitnessedGameTime = socialTag.contains("LastDeathWitnessedGameTime")
                        ? socialTag.getLong("LastDeathWitnessedGameTime") : -1L;
                memory.lastDeathName = socialTag.getString("LastDeathName");
                memory.rapport = clamp(socialTag.getInt("Rapport"), -100, 100);
                memory.lastConversationGameTime = socialTag.contains("LastConversationGameTime")
                        ? socialTag.getLong("LastConversationGameTime") : -1L;
                this.socialMemories.put(socialTag.getUUID("Npc"), memory);
                if (this.socialMemories.size() > MAX_SOCIAL_CONTACTS) {
                    Iterator<UUID> iterator = this.socialMemories.keySet().iterator();
                    iterator.next();
                    iterator.remove();
                }
            }
        }

        this.applyPersonalityAttributes();
        this.refreshDimensions();
    }

    /**
     * The higher-UUID member holds position and faces the speaker while the lower-UUID
     * member's ApproachAcquaintanceGoal runs the conversation. Pair ownership prevents
     * duplicate dialogue and competing movement goals.
     */
    private final class SocialConversationPartnerGoal extends Goal {
        private HumanNpcEntity partner;

        private SocialConversationPartnerGoal() {
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (socialConversationPartner == null || getUUID().compareTo(socialConversationPartner) < 0
                    || socialConversationUntilGameTime <= level().getGameTime()
                    || getTarget() != null || isRetaliating() || isKnockedDown()) {
                return false;
            }
            partner = findSocialPartner(socialConversationPartner, 14.0D);
            return partner != null && partner.socialConversationPartner != null
                    && partner.socialConversationPartner.equals(getUUID())
                    && partner.isAlive() && partner.getTarget() == null;
        }

        @Override
        public boolean canContinueToUse() {
            return partner != null && partner.isAlive()
                    && socialConversationUntilGameTime > level().getGameTime()
                    && socialConversationPartner != null
                    && socialConversationPartner.equals(partner.getUUID())
                    && partner.socialConversationPartner != null
                    && partner.socialConversationPartner.equals(getUUID())
                    && getTarget() == null && !isRetaliating()
                    && !isKnockedDown() && distanceToSqr(partner) <= 100.0D;
        }

        @Override
        public void start() {
            getNavigation().stop();
        }

        @Override
        public void tick() {
            getNavigation().stop();
            setSprinting(false);
            if (partner != null) getLookControl().setLookAt(partner, 25.0F, 25.0F);
        }

        @Override
        public void stop() {
            getNavigation().stop();
            if (socialConversationPartner != null) {
                socialConversationPartner = null;
                socialConversationUntilGameTime = Long.MIN_VALUE;
            }
            partner = null;
        }
    }

    /**
     * A social stroll is shared by two to four familiar residents. Each participant follows
     * a nearby offset waypoint, so they move as a loose group instead of stacking into one block.
     */
    private final class SocialWalkGoal extends Goal {
        private HumanNpcEntity partner;
        private int repathDelay;

        private SocialWalkGoal() {
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (socialWalkPartner == null || socialWalkUntilGameTime <= level().getGameTime()
                    || getTarget() != null || isRetaliating() || isKnockedDown()
                    || !isWithinDailyActivityWindow()) {
                return false;
            }
            partner = findSocialPartner(socialWalkPartner, 32.0D);
            return partner != null && partner.isAlive() && partner.getTarget() == null
                    && !partner.isRetaliating() && !partner.isKnockedDown()
                    && socialWalkDestination.distanceToSqr(position()) > 4.0D;
        }

        @Override
        public boolean canContinueToUse() {
            return partner != null && partner.isAlive()
                    && socialWalkUntilGameTime > level().getGameTime()
                    && getTarget() == null && !isRetaliating() && !isKnockedDown()
                    && partner.getTarget() == null && !partner.isRetaliating()
                    && distanceToSqr(partner) <= 576.0D
                    && socialWalkDestination.distanceToSqr(position()) > 4.0D;
        }

        @Override
        public void start() {
            repathDelay = 0;
        }

        @Override
        public void tick() {
            if (partner == null) return;
            getLookControl().setLookAt(partner, 20.0F, 20.0F);
            if (repathDelay-- <= 0 || getNavigation().isDone()) {
                getNavigation().moveTo(
                        socialWalkDestination.x, socialWalkDestination.y, socialWalkDestination.z, 0.74D);
                repathDelay = 35;
            }
        }

        @Override
        public void stop() {
            getNavigation().stop();
            socialWalkPartner = null;
            socialWalkUntilGameTime = Long.MIN_VALUE;
            socialWalkDestination = Vec3.ZERO;
            partner = null;
        }
    }

    /**
     * The lower-UUID resident initiates one short, two-way conversation with a known neighbour.
     * The exchange is visible to nearby players, while the actual relationship is stored in NBT.
     */
    private final class ApproachAcquaintanceGoal extends Goal {
        private HumanNpcEntity target;
        private long nextSearchTick;
        private int conversationTicks;
        private int replyDelay;
        private int topic = -1;
        private int repathDelay;
        private boolean talking;

        private ApproachAcquaintanceGoal() {
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            long now = level().getGameTime();
            if (now < nextSearchTick || (lastSocialApproachTick != Long.MIN_VALUE
                    && now - lastSocialApproachTick < 600L)
                    || !isAvailableForSocializing() || getNavigation().isInProgress()) {
                return false;
            }
            nextSearchTick = now + 40L + random.nextInt(40);
            HumanNpcEntity candidate = null;
            double nearestDistance = Double.MAX_VALUE;
            java.util.List<HumanNpcEntity> nearby = level().getEntitiesOfClass(
                    HumanNpcEntity.class,
                    getBoundingBox().inflate(10.0D),
                    other -> other != HumanNpcEntity.this && other.isAlive()
                            && other.getUUID().compareTo(getUUID()) > 0
                            && other.isAvailableForSocializing()
            );
            for (HumanNpcEntity other : nearby) {
                SocialMemory memory = socialMemories.get(other.getUUID());
                if (memory == null || memory.familiarity < 20 || memory.rapport <= -70
                        || (memory.lastConversationGameTime >= 0L
                        && now - memory.lastConversationGameTime < 900L)) {
                    continue;
                }
                double distance = distanceToSqr(other);
                if (distance < 9.0D || distance > 100.0D || distance >= nearestDistance) continue;
                candidate = other;
                nearestDistance = distance;
            }
            target = candidate;
            return target != null;
        }

        @Override
        public boolean canContinueToUse() {
            if (target == null || !target.isAlive() || getTarget() != null || isRetaliating()
                    || isKnockedDown() || witnessSprintUntilGameTime > level().getGameTime()
                    || distanceToSqr(target) > 196.0D) {
                return false;
            }
            if (talking) {
                return socialConversationPartner != null
                        && socialConversationPartner.equals(target.getUUID())
                        && target.socialConversationPartner != null
                        && target.socialConversationPartner.equals(getUUID())
                        && socialConversationUntilGameTime > level().getGameTime();
            }
            return isWithinDailyActivityWindow()
                    && (distanceToSqr(target) <= 6.25D || !getNavigation().isDone());
        }

        @Override
        public void start() {
            lastSocialApproachTick = level().getGameTime();
            repathDelay = 0;
        }

        @Override
        public void tick() {
            if (target == null) return;
            getLookControl().setLookAt(target, 25.0F, 25.0F);

            if (!talking && distanceToSqr(target) > 6.25D) {
                if (repathDelay-- <= 0 || getNavigation().isDone()) {
                    getNavigation().moveTo(target, 0.72D);
                    repathDelay = 18;
                }
                return;
            }

            if (!talking) {
                getNavigation().stop();
                topic = beginSocialConversation(target);
                conversationTicks = 65 + random.nextInt(36);
                replyDelay = 24 + random.nextInt(12);
                talking = true;
            }

            getNavigation().stop();
            setSprinting(false);
            getLookControl().setLookAt(target, 25.0F, 25.0F);
            if (replyDelay > 0 && --replyDelay == 0) {
                broadcastSocialDialogueLine(target, thisEntity(), topic, true);
            }
            if (--conversationTicks <= 0) {
                HumanNpcEntity conversationPartner = target;
                completeSocialConversation(conversationPartner, topic);
                target = null;
                talking = false;
            }
        }

        private HumanNpcEntity thisEntity() {
            return HumanNpcEntity.this;
        }

        @Override
        public void stop() {
            getNavigation().stop();
            if (talking && target != null) {
                if (target.socialConversationPartner != null
                        && target.socialConversationPartner.equals(getUUID())) {
                    target.socialConversationPartner = null;
                    target.socialConversationUntilGameTime = Long.MIN_VALUE;
                }
                socialConversationPartner = null;
                socialConversationUntilGameTime = Long.MIN_VALUE;
            }
            target = null;
            talking = false;
            conversationTicks = 0;
            replyDelay = 0;
            topic = -1;
            repathDelay = 0;
        }
    }

    /**
     * Holds movement and combat while the civilian is visibly down. The vanilla swimming pose
     * supplies the low player-like silhouette and reduced hitbox until recovery.
     */
    private final class KnockdownGoal extends Goal {
        private KnockdownGoal() {
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
        }

        @Override
        public boolean canUse() {
            return isKnockedDown();
        }

        @Override
        public boolean canContinueToUse() {
            return isKnockedDown();
        }

        @Override
        public void start() {
            getNavigation().stop();
            setSprinting(false);
        }

        @Override
        public void tick() {
            getNavigation().stop();
            setSprinting(false);
        }

        @Override
        public void stop() {
            getNavigation().stop();
        }
    }

    /**
     * A short shock response: look toward the place where a familiar civilian fell and pause
     * ordinary movement. Higher-priority threat and combat goals can interrupt it immediately.
     */
    private final class DeathShockGoal extends Goal {
        private DeathShockGoal() {
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            return deathShockUntilGameTime > level().getGameTime()
                    && !isRetaliating() && getTarget() == null
                    && witnessSprintUntilGameTime <= level().getGameTime();
        }

        @Override
        public boolean canContinueToUse() {
            return canUse();
        }

        @Override
        public void start() {
            getNavigation().stop();
        }

        @Override
        public void tick() {
            getNavigation().stop();
            getLookControl().setLookAt(deathShockPosition.x, deathShockPosition.y + 1.0D,
                    deathShockPosition.z, 20.0F, 30.0F);
        }
    }

    /**
     * Follows a player who has earned enough trust. The goal never overrides danger or combat
     * because it has lower priority and explicitly checks the current target/retaliation state.
     */
    private final class FollowPlayerGoal extends Goal {
        private Player target;
        private int repathDelay;

        private FollowPlayerGoal() {
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (followingPlayer == null || level().getGameTime() >= followUntilGameTime
                    || isRetaliating() || getTarget() != null
                    || witnessSprintUntilGameTime > level().getGameTime()) {
                target = null;
                return false;
            }
            target = findFollowingPlayer();
            if (target == null || !target.isAlive()) {
                followingPlayer = null;
                followUntilGameTime = Long.MIN_VALUE;
                return false;
            }
            return distanceToSqr(target) > 9.0D
                    && distanceToSqr(target) <= FOLLOW_MAX_DISTANCE_SQR;
        }

        @Override
        public boolean canContinueToUse() {
            return target != null && target.isAlive()
                    && followingPlayer != null && followingPlayer.equals(target.getUUID())
                    && level().getGameTime() < followUntilGameTime
                    && !isRetaliating() && getTarget() == null
                    && distanceToSqr(target) > 6.25D
                    && distanceToSqr(target) <= FOLLOW_MAX_DISTANCE_SQR;
        }

        @Override
        public void start() {
            repathDelay = 0;
        }

        @Override
        public void tick() {
            if (!canContinueToUse()) return;
            getLookControl().setLookAt(target, 30.0F, 30.0F);
            double distance = distanceToSqr(target);
            boolean running = distance > 100.0D;
            setSprinting(running);
            if (repathDelay-- <= 0 || !getNavigation().isInProgress()) {
                getNavigation().moveTo(target, running ? 1.25D : 1.0D);
                repathDelay = 8;
            }
        }

        @Override
        public void stop() {
            // A witness may have replaced our route with an escape route. Do not erase it
            // when the follow goal yields to the higher-priority witness reaction.
            boolean witnessEscapeActive = witnessSprintUntilGameTime > level().getGameTime();
            if (!witnessEscapeActive) {
                getNavigation().stop();
                setSprinting(false);
            }
            if (target == null || !target.isAlive() || target.isRemoved()
                    || distanceToSqr(target) > FOLLOW_MAX_DISTANCE_SQR) {
                followingPlayer = null;
                followUntilGameTime = Long.MIN_VALUE;
            }
            target = null;
            repathDelay = 0;
        }
    }

    private static final class SocialMemory {
        private int familiarity;
        private int encounters;
        private int rapport;
        private long lastConversationGameTime = -1L;
        private int grief;
        private long lastSeenGameTime = -1L;
        private long lastDeathWitnessedGameTime = -1L;
        private String lastDeathName = "";
    }

    private static final class PlayerMemory {
        private int trust;
        private int fear;
        private int encounters;
        private long lastInteractionTick = Long.MIN_VALUE;
        private long lastRobberyTick = Long.MIN_VALUE;
        private String lastMurderedNpcName = "";
        private long lastMurderWitnessedGameTime = Long.MIN_VALUE;
    }
}
