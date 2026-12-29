package ru.huhumn.entity;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.Holder;
import net.minecraft.tags.PoiTypeTags;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;
import java.util.EnumSet;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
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
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.util.Mth;
import ru.huhumn.Huhumn;
import ru.huhumn.item.WitnessEnvelopeItem;
import ru.huhumn.block.CityPropBlock;
import ru.huhumn.compat.VisceralCompat;
import ru.huhumn.career.CareerManager;
import ru.huhumn.career.CareerProgression;
import ru.huhumn.population.UrbanPopulationManager;
import ru.huhumn.police.PoliceManager;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Predicate;

/**
 * Persistent civilian NPC with deterministic identity, personality-driven movement
 * and a small bounded memory of players it has met.
 */
public class HumanNpcEntity extends PathfinderMob {
    public enum SuspicionStage {
        UNAWARE, WATCHFUL, SUSPICIOUS, ALARMED, IDENTIFIED
    }

    private static final int MAX_REMEMBERED_PLAYERS = 12;
    private static final int MAX_SOCIAL_CONTACTS = 8;
    private static final int MAX_LOCAL_BRAWL_RESPONDERS = 3;
    private static final long SOCIAL_SCAN_INTERVAL = 100L;
    // Acquaintances naturally fade if two civilians have not met for seven in-game days.
    private static final long SOCIAL_MEMORY_RETENTION_TICKS = 24000L * 7L;
    private static final long ROBBERY_COOLDOWN_TICKS = 600L;
    private static final long WITNESS_CRIME_MEMORY_COOLDOWN_TICKS = 160L;
    private static final double SOCIAL_SCAN_RADIUS = 10.0D;
    private static final int ROUTINE_POI_SEARCH_RADIUS = 48;
    private static final long ROUTINE_POI_REVISIT_TICKS = 24_000L;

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
    private static final EntityDataAccessor<Integer> INJURY_TICKS =
            SynchedEntityData.defineId(HumanNpcEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> INJURY_SEVERITY =
            SynchedEntityData.defineId(HumanNpcEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Boolean> POLICE_OFFICER =
            SynchedEntityData.defineId(HumanNpcEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> SMOKING =
            SynchedEntityData.defineId(HumanNpcEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> SURRENDER_TICKS =
            SynchedEntityData.defineId(HumanNpcEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> BENCH_RESTING =
            SynchedEntityData.defineId(HumanNpcEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> SOCIAL_TALKING =
            SynchedEntityData.defineId(HumanNpcEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Component> TALK_BUBBLE_TEXT =
            SynchedEntityData.defineId(HumanNpcEntity.class, EntityDataSerializers.COMPONENT);
    private static final EntityDataAccessor<Boolean> TALK_BUBBLE_VISIBLE =
            SynchedEntityData.defineId(HumanNpcEntity.class, EntityDataSerializers.BOOLEAN);

    private static final int MAX_KNOCKDOWN_TICKS = 70;
    private static final int MAX_SURRENDER_TICKS = 160;
    private static final int MAX_INJURY_TICKS = 400;
    private static final double POLICE_MOVEMENT_SPEED = 0.29D;
    private static final UUID INJURY_SPEED_MODIFIER_ID =
            UUID.fromString("d372df65-321f-4e31-b260-c1f76b96b62d");

    // Insertion order is deliberately used: the oldest remembered player is evicted first.
    private final Map<UUID, PlayerMemory> playerMemories = new LinkedHashMap<>();
    // Bounded acquaintance memory: civilians remember a small number of nearby residents.
    private final Map<UUID, SocialMemory> socialMemories = new LinkedHashMap<>();
    private long lastSocialApproachTick = Long.MIN_VALUE;
    // A conversation is a short-lived pair link, never part of the NPC's saved identity.
    private HumanNpcEntity socialConversationPartner;
    private long socialConversationUntilGameTime = Long.MIN_VALUE;
    // A speech bubble is transient: its text is synchronized, but its expiry is not saved to NBT.
    private long talkBubbleUntilGameTime = Long.MIN_VALUE;
    // Per-resident ambient speech throttle; transient and intentionally not saved to NBT.
    private long nextAmbientGreetingGameTime = Long.MIN_VALUE;
    private long nextSocialConversationParticleGameTime = Long.MIN_VALUE;
    // Routine POI navigation is transient: destinations are rediscovered safely after a reload.
    private BlockPos lastVisitedRoutinePoi;
    private long lastVisitedRoutinePoiGameTime = Long.MIN_VALUE;
    private long nextRoutineDestinationSearchTick = Long.MIN_VALUE;
    private long nextBenchSearchGameTime = Long.MIN_VALUE;
    private BlockPos benchRestPosition;
    private BlockPos benchRestApproachPosition;
    private long angryUntilGameTime = 0L;
    private long witnessSprintUntilGameTime = Long.MIN_VALUE;
    private UUID followingPlayer;
    private long followUntilGameTime = Long.MIN_VALUE;
    private long deathShockUntilGameTime = Long.MIN_VALUE;
    private long policePursuitUntilGameTime = Long.MIN_VALUE;
    private int policeSurrenderTicks;
    private BlockPos policeInvestigationPosition;
    private int policeInvestigationCaseId;
    private long policeInvestigationUntilGameTime = Long.MIN_VALUE;
    private int policeInvestigationTicks;
    private int policeInvestigationRepathDelay;
    private long lastGunfireReactionGameTime = Long.MIN_VALUE;
    private long panicFleeUntilGameTime = Long.MIN_VALUE;
    private Vec3 panicEscapePosition = Vec3.ZERO;
    private Vec3 panicLookAtPosition = Vec3.ZERO;
    private Vec3 surrenderLookAtPosition = Vec3.ZERO;
    private double panicEscapeSpeed = 1.0D;
    private boolean panicSprint;
    private Vec3 deathShockPosition = Vec3.ZERO;
    private long nextCorpseScanGameTime = Long.MIN_VALUE;
    // Ambient city passers-by are managed separately from hand-placed persistent NPCs.
    private boolean ambientPopulation;
    private ItemStack mainHandBeforeSmoking = ItemStack.EMPTY;
    // Appearance is immutable for a saved identity; reuse it instead of rebuilding Random streams in render hooks.
    private transient NpcAppearance cachedAppearance;
    private transient int cachedAppearanceSeed = Integer.MIN_VALUE;

    private static final long FOLLOW_DURATION_TICKS = 2400L;
    private static final double FOLLOW_MAX_DISTANCE_SQR = 4096.0D;
    private static final int BENCH_SEARCH_RADIUS = 10;

    private record BenchCandidate(BlockPos bench, BlockPos approach, Direction facing,
                                  double distanceSqr) {}

    private record ConversationContext(String topic, String value) {}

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
        // A badly frightened civilian may stop fighting and visibly surrender instead.
        this.goalSelector.addGoal(0, new SurrenderGoal());
        // Civilians normally panic when hurt. A deliberate counterattack interrupts panic instead of
        // making the NPC run away and attack at the same time.
        this.goalSelector.addGoal(0, new PanicGoal(this, 1.50D) {
            @Override
            public boolean canUse() {
                return !isKnockedDown() && !isSurrendering() && !isRetaliating() && super.canUse();
            }

            @Override
            public boolean canContinueToUse() {
                return !isKnockedDown() && !isSurrendering() && !isRetaliating() && super.canContinueToUse();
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
                return !isSurrendering() && !isRetaliating() && getPersonality().avoidsMonsters() && super.canUse();
            }

            @Override
            public boolean canContinueToUse() {
                return !isSurrendering() && !isRetaliating() && getPersonality().avoidsMonsters() && super.canContinueToUse();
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
        this.goalSelector.addGoal(2, new PanicFleeGoal());
        this.goalSelector.addGoal(3, new NpcCombatGoal());
        // Officers assigned to a reported crime visit the scene and examine it before returning to patrol.
        this.goalSelector.addGoal(4, new PoliceInvestigationGoal());
        // A civilian briefly freezes and looks toward a familiar resident's death scene.
        // This yields to all danger responses and combat, but interrupts casual movement.
        this.goalSelector.addGoal(4, new DeathShockGoal());
        // A civilian may accompany a trusted player, but this goal yields to panic, threats and combat.
        this.goalSelector.addGoal(5, new FollowPlayerGoal());
        // Residents investigate bodies after the initial panic; rare sanitation workers clean them.
        this.goalSelector.addGoal(6, new CorpseDiscoveryGoal());
        this.goalSelector.addGoal(2, new AvoidEntityGoal<Player>(this, Player.class, 10.0F,
                1.30D, 1.60D,
                entity -> entity instanceof Player target && shouldAvoidPlayer(target)) {
            @Override
            public boolean canUse() {
                return !isSurrendering() && !isRetaliating() && super.canUse();
            }

            @Override
            public boolean canContinueToUse() {
                return !isSurrendering() && !isRetaliating() && super.canContinueToUse();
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
        // Civilian daily rhythm: personality-specific activity windows create different routines.
        // At night civilians stop starting casual walks, but remain alert and can still flee danger.
        this.goalSelector.addGoal(6, new ApproachAcquaintanceGoal());
        // Real homes, workstations and village bells provide meaningful daily destinations.
        // Random strolling remains a fallback when no suitable POI is nearby.
        this.goalSelector.addGoal(7, new DailyDestinationGoal());
        // Persistent residents occasionally use actual city benches during their social hours.
        // The goal is bounded, yields to danger, and never creates a saved passenger entity.
        this.goalSelector.addGoal(8, new BenchRestGoal());
        // A small civilian-life detail: selected residents pause for a cigarette now and then.
        // This is a low-priority idle activity and always yields to danger, combat and travel.
        this.goalSelector.addGoal(9, new SmokingGoal());
        this.goalSelector.addGoal(10, new WaterAvoidingRandomStrollGoal(this, 0.8D) {
            @Override
            public boolean canUse() {
                return !HumanNpcEntity.this.isSmoking()
                        && !HumanNpcEntity.this.isSociallyTalking()
                        && HumanNpcEntity.this.isWithinDailyActivityWindow()
                        && super.canUse();
            }

            @Override
            public boolean canContinueToUse() {
                return !HumanNpcEntity.this.isSmoking()
                        && !HumanNpcEntity.this.isSociallyTalking() && super.canContinueToUse();
            }
        });
        this.goalSelector.addGoal(11, new LookAtPlayerGoal(this, HumanNpcEntity.class, 7.0F));
        this.goalSelector.addGoal(12, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(13, new RandomLookAroundGoal(this));
    }

    @Override
    public void tick() {
        super.tick();
        if (isCorpse()) {
            if (!level().isClientSide) tickCorpseState();
            return;
        }
        if (level().isClientSide || !isAlive()) {
            return;
        }

        tickTalkBubble();
        tickSocialConversation();
        tickAmbientGreeting();

        // Ambient passers-by are temporary population, not permanent world entities. Keep them
        // while any player is nearby and remove them when the area unloads from human activity.
        if (ambientPopulation && tickCount % 100 == 0
                && UrbanPopulationManager.shouldDespawnAmbient(this)) {
            discard();
            return;
        }

        // Injury recovery continues even while the civilian is down, so standing up never clears
        // the limp early. The timer is server-authoritative and its state is synchronized below.
        int injuryTicks = entityData.get(INJURY_TICKS);
        if (injuryTicks > 0) {
            int remainingInjuryTicks = injuryTicks - 1;
            entityData.set(INJURY_TICKS, remainingInjuryTicks);
            if (remainingInjuryTicks <= 0) {
                entityData.set(INJURY_SEVERITY, 0.0F);
                updateInjuryMovementModifier();
            }
        }

        // A prone civilian cannot move, sprint or keep running its social scans. Knockdown time is
        // synchronized so clients render the same recovery window without predicting it locally.
        int surrenderTicks = entityData.get(SURRENDER_TICKS);
        if (surrenderTicks > 0) {
            int remainingSurrender = surrenderTicks - 1;
            entityData.set(SURRENDER_TICKS, remainingSurrender);
            if (remainingSurrender <= 0) {
                setPose(isInWaterOrBubble() ? Pose.SWIMMING : Pose.STANDING);
            } else if (getPose() != Pose.CROUCHING) {
                setPose(Pose.CROUCHING);
            }
        }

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
        if (isPoliceOfficer() && policePursuitUntilGameTime != Long.MIN_VALUE) {
            if (level().getGameTime() >= policePursuitUntilGameTime
                    || !(getTarget() instanceof Player suspect)
                    || !suspect.isAlive() || suspect.isSpectator()) {
                endPolicePursuit();
            } else {
                double distanceSqr = distanceToSqr(suspect);
                boolean surrendering = distanceSqr <= 16.0D
                        && hasLineOfSight(suspect)
                        && suspect.isShiftKeyDown()
                        && suspect.getMainHandItem().isEmpty()
                        && suspect.getOffhandItem().isEmpty();
                if (surrendering) {
                    policeSurrenderTicks++;
                    if (policeSurrenderTicks >= 40) {
                        PoliceManager.completeArrest((ServerLevel) level(), suspect, this);
                        policeSurrenderTicks = 0;
                    }
                } else {
                    policeSurrenderTicks = 0;
                }
            }
        }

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

    private void beginSocialConversation(HumanNpcEntity other) {
        if (other == null || other == this || isSociallyTalking() || other.isSociallyTalking()
                || other.isRemoved() || other.level() != level()) {
            return;
        }

        long now = level().getGameTime();
        int sharedPersonalityBonus = (getPersonality().conversationDurationBonus()
                + other.getPersonality().conversationDurationBonus()) / 2;
        long duration = Math.max(70L, Math.min(240L,
                100L + random.nextInt(80) + sharedPersonalityBonus));
        setSocialConversationState(other, now + duration);
        other.setSocialConversationState(this, now + duration);

        SocialMemory ownMemory = socialMemoryFor(other.getUUID());
        SocialMemory otherMemory = other.socialMemoryFor(getUUID());
        ownMemory.familiarity = clamp(ownMemory.familiarity + 2, 0, 100);
        otherMemory.familiarity = clamp(otherMemory.familiarity + 2, 0, 100);
    }

    private void setSocialConversationState(HumanNpcEntity partner, long untilGameTime) {
        socialConversationPartner = partner;
        socialConversationUntilGameTime = untilGameTime;
        nextSocialConversationParticleGameTime = level().getGameTime() + 12L;
        entityData.set(SOCIAL_TALKING, true);
        getNavigation().stop();
        setSprinting(false);
    }

    private void clearSocialConversationState() {
        socialConversationPartner = null;
        socialConversationUntilGameTime = Long.MIN_VALUE;
        nextSocialConversationParticleGameTime = Long.MIN_VALUE;
        entityData.set(SOCIAL_TALKING, false);
    }

    private void endSocialConversation() {
        HumanNpcEntity partner = socialConversationPartner;
        clearSocialConversationState();
        if (partner != null && !partner.isRemoved()
                && partner.socialConversationPartner == this) {
            partner.clearSocialConversationState();
        }
    }

    private boolean shouldInterruptSocialConversation() {
        long now = level().getGameTime();
        return !isAlive() || isPoliceOfficer() || isKnockedDown() || isSurrendering()
                || isRetaliating() || getTarget() != null || followingPlayer != null
                || isSprinting() || isSmoking() || isBenchResting() || hurtTime > 0
                || !onGround() || isInWaterOrBubble() || !isWithinDailyActivityWindow()
                || witnessSprintUntilGameTime > now || deathShockUntilGameTime > now
                || panicFleeUntilGameTime > now;
    }

    private net.minecraft.core.particles.SimpleParticleType conversationParticle() {
        return switch (getPersonality()) {
            case FRIENDLY -> ParticleTypes.HEART;
            case NERVOUS -> ParticleTypes.CLOUD;
            case BOLD -> ParticleTypes.NOTE;
            case LAZY -> ParticleTypes.SMOKE;
            case CURIOUS -> ParticleTypes.ENCHANT;
            case CALM -> ParticleTypes.HAPPY_VILLAGER;
        };
    }

    private void tickSocialConversation() {
        if (!isSociallyTalking()) {
            return;
        }

        HumanNpcEntity partner = socialConversationPartner;
        long now = level().getGameTime();
        if (partner == null || partner.isRemoved() || !partner.isAlive()
                || partner.level() != level() || partner.socialConversationPartner != this
                || !partner.isSociallyTalking() || now >= socialConversationUntilGameTime
                || now >= partner.socialConversationUntilGameTime
                || distanceToSqr(partner) > 25.0D
                || shouldInterruptSocialConversation()
                || partner.shouldInterruptSocialConversation()
                || !hasLineOfSight(partner) || !partner.hasLineOfSight(this)) {
            endSocialConversation();
            return;
        }

        getNavigation().stop();
        setSprinting(false);
        getLookControl().setLookAt(partner, 28.0F, 28.0F);

        // Only the lower UUID emits the shared cue, keeping particle work bounded to one NPC per pair.
        if (getUUID().compareTo(partner.getUUID()) < 0
                && now >= nextSocialConversationParticleGameTime
                && level() instanceof ServerLevel serverLevel) {
            net.minecraft.core.particles.SimpleParticleType cue = conversationParticle();
            serverLevel.sendParticles(cue,
                    getX(), getY() + getBbHeight() + 0.12D, getZ(),
                    1, 0.16D, 0.10D, 0.16D, 0.0D);
            serverLevel.sendParticles(cue,
                    partner.getX(), partner.getY() + partner.getBbHeight() + 0.12D, partner.getZ(),
                    1, 0.16D, 0.10D, 0.16D, 0.0D);
            nextSocialConversationParticleGameTime = now + 28L + random.nextInt(18);
        }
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

    private void notifyNearbyWitnesses(Player player, String crimeType) {
        if (level().isClientSide || player == null || !(level() instanceof ServerLevel serverLevel)) return;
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
        int remainingSpeechSlots = 2;
        int remainingRumorSlots = 3;
        java.util.List<HumanNpcEntity> identifyingWitnesses = new java.util.ArrayList<>();

        for (HumanNpcEntity witness : witnesses) {
            if (witness.getTarget() == player && witness.angryUntilGameTime > now) {
                continue;
            }
            boolean newIncident = witness.canRecordWitnessedCrime(player);
            boolean maySpeak = newIncident && remainingSpeechSlots > 0;
            boolean joinedFight = witness.rememberWitnessedCrime(
                    player, this, remainingResponseSlots > 0, maySpeak, crimeType);
            if (witness.getSuspicionStage(player) == SuspicionStage.IDENTIFIED) {
                identifyingWitnesses.add(witness);
            }
            if (maySpeak) remainingSpeechSlots--;
            if (joinedFight) remainingResponseSlots--;
            if (newIncident && remainingRumorSlots > 0
                    && witness.spreadCrimeRumor(player, crimeType, this)) {
                remainingRumorSlots--;
            }
        }
        if (!witnesses.isEmpty()) {
            PoliceManager.reportCrime(serverLevel, player, position(), crimeType, witnesses, identifyingWitnesses);
        }
    }

    /**
     * Shares a first-hand account with at most one nearby acquaintance.
     * The caller caps total listeners per incident; recipients never relay rumours further.
     */
    private boolean spreadCrimeRumor(Player offender, String crimeType, HumanNpcEntity crimeVictim) {
        if (level().isClientSide || offender == null || !isAlive()) return false;
        java.util.List<HumanNpcEntity> listeners = level().getEntitiesOfClass(
                HumanNpcEntity.class,
                getBoundingBox().inflate(8.0D),
                listener -> listener != this && listener != crimeVictim && listener.isAlive()
                        && socialMemories.containsKey(listener.getUUID())
                        && hasLineOfSight(listener)
        );
        listeners.sort(Comparator.comparingDouble(this::distanceToSqr));
        for (HumanNpcEntity listener : listeners) {
            if (listener.rememberRumoredCrime(offender, crimeType)) return true;
        }
        return false;
    }

    /**
     * Shares a murder account with one existing acquaintance. It is invoked only by a direct
     * witness who identified the offender; the death event caps recipients at three.
     */
    public boolean spreadMurderRumor(HumanNpcEntity deceased, Player offender) {
        if (level().isClientSide || deceased == null || offender == null || !isAlive()
                || deceased.level() != level() || offender.level() != level()) {
            return false;
        }

        java.util.List<HumanNpcEntity> listeners = level().getEntitiesOfClass(
                HumanNpcEntity.class,
                getBoundingBox().inflate(8.0D),
                listener -> listener != this && listener != deceased && listener.isAlive()
                        && !listener.isPoliceOfficer()
                        && socialMemories.containsKey(listener.getUUID())
                        && hasLineOfSight(listener)
        );
        listeners.sort(Comparator.comparingDouble(this::distanceToSqr));
        String victimName = deceased.getNpcName();
        for (HumanNpcEntity listener : listeners) {
            if (listener.rememberRumoredMurder(offender, victimName)) return true;
        }
        return false;
    }

    private boolean canRememberRumoredCrime(Player offender) {
        if (level().isClientSide || offender == null || !isAlive() || offender.level() != level()) {
            return false;
        }
        long now = level().getGameTime();
        PlayerMemory existing = playerMemories.get(offender.getUUID());
        if (existing == null) return true;

        // A recent first-hand murder account always outranks a later rumour about that player.
        if (existing.lastMurderWitnessedGameTime != Long.MIN_VALUE
                && now >= existing.lastMurderWitnessedGameTime
                && now - existing.lastMurderWitnessedGameTime <= 72000L) {
            return false;
        }
        if (existing.lastWitnessedCrimeGameTime != Long.MIN_VALUE
                && now >= existing.lastWitnessedCrimeGameTime) {
            long age = now - existing.lastWitnessedCrimeGameTime;
            // Do not downgrade a recent first-hand memory into hearsay, or duplicate a fresh rumour.
            if ((!existing.lastWitnessedCrimeWasRumor && age <= 72000L)
                    || age < WITNESS_CRIME_MEMORY_COOLDOWN_TICKS) {
                return false;
            }
        }
        return true;
    }

    private boolean rememberRumoredCrime(Player offender, String crimeType) {
        if (!canRememberRumoredCrime(offender)) return false;
        long now = level().getGameTime();
        PlayerMemory memory = memoryFor(offender.getUUID());
        memory.lastWitnessedCrimeGameTime = now;
        memory.lastWitnessedCrimeType = crimeType;
        memory.lastWitnessedCrimeWasRumor = true;
        recordSuspicion(memory, 18, false, now);
        memory.trust = clamp(memory.trust - 8, -100, 100);
        memory.fear = clamp(memory.fear + 12, 0, 100);
        memory.encounters = Math.max(1, memory.encounters);
        return true;
    }

    private boolean rememberRumoredMurder(Player offender, String victimName) {
        if (!canRememberRumoredCrime(offender) || victimName == null || victimName.isBlank()) {
            return false;
        }
        long now = level().getGameTime();
        PlayerMemory memory = memoryFor(offender.getUUID());
        memory.lastWitnessedCrimeGameTime = now;
        memory.lastWitnessedCrimeType = "murder";
        memory.lastWitnessedCrimeWasRumor = true;
        memory.lastRumoredMurderNpcName = victimName.length() <= 64
                ? victimName : victimName.substring(0, 64);
        recordSuspicion(memory, 22, false, now);
        memory.trust = clamp(memory.trust - 10, -100, 100);
        memory.fear = clamp(memory.fear + 16, 0, 100);
        memory.encounters = Math.max(1, memory.encounters);
        return true;
    }

    private boolean canRecordWitnessedCrime(Player player) {
        PlayerMemory memory = playerMemories.get(player.getUUID());
        long now = level().getGameTime();
        return memory == null || memory.lastWitnessedCrimeGameTime == Long.MIN_VALUE
                || now - memory.lastWitnessedCrimeGameTime >= WITNESS_CRIME_MEMORY_COOLDOWN_TICKS;
    }

    private boolean rememberWitnessedCrime(Player player, HumanNpcEntity victim,
                                           boolean mayJoinFight, boolean maySpeak, String crimeType) {
        long now = level().getGameTime();
        PlayerMemory memory = memoryFor(player.getUUID());
        if (memory.lastWitnessedCrimeGameTime != Long.MIN_VALUE
                && now - memory.lastWitnessedCrimeGameTime < WITNESS_CRIME_MEMORY_COOLDOWN_TICKS) {
            return false;
        }
        memory.lastWitnessedCrimeGameTime = now;
        memory.lastWitnessedCrimeType = crimeType;
        memory.lastWitnessedCrimeWasRumor = false;
        recordSuspicion(memory, 100, true, now);
        int trustLoss = switch (crimeType) {
            case "assault" -> 16;
            case "robbery" -> 14;
            default -> 12;
        };
        int fearGain = switch (crimeType) {
            case "assault" -> 28;
            case "robbery" -> 22;
            default -> 18;
        };
        memory.trust = clamp(memory.trust - trustLoss, -100, 100);
        memory.fear = clamp(memory.fear + fearGain, 0, 100);
        memory.encounters = Math.max(1, memory.encounters);

        if (maySpeak) broadcastCrimeReaction();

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
     * Records a nearby resident's death and triggers a short crowd-panic response.
     * Civilian temperament changes dialogue and social-memory strength, not the decision
     * to flee; police are deliberately left to their separate law-enforcement AI.
     */
    public void witnessNpcDeath(HumanNpcEntity deceased, Player attacker, boolean maySpeak) {
        if (level().isClientSide || !isAlive() || deceased == null || deceased == this) return;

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
            criminalMemory.lastRumoredMurderNpcName = "";
            recordSuspicion(criminalMemory, 100, true, now);
        }

        if (maySpeak) {
            broadcastDeathReaction(deceased, attacker, familiarity);
        }

        // A fatal incident overrides ordinary civilian routines and even Bold personalities.
        // Police keep their law-enforcement behaviour; every other nearby resident gets a
        // short, directional panic route and stops following or fighting the player.
        if (!isPoliceOfficer()) {
            angryUntilGameTime = Long.MIN_VALUE;
            setTarget(null);
            followingPlayer = null;
            followUntilGameTime = Long.MIN_VALUE;
            deathShockUntilGameTime = Long.MIN_VALUE;

            Vec3 danger = attacker == null ? deceased.position() : attacker.position();
            Vec3 away = position().subtract(danger);
            if (away.lengthSqr() < 1.0E-4D) {
                away = new Vec3(random.nextBoolean() ? 1.0D : -1.0D, 0.0D,
                        random.nextBoolean() ? 1.0D : -1.0D);
            }
            Vec3 dispersion = new Vec3((random.nextDouble() - 0.5D) * 0.28D, 0.0D,
                    (random.nextDouble() - 0.5D) * 0.28D);
            Vec3 direction = away.normalize().add(dispersion).normalize();
            double escapeDistance = 16.0D + random.nextDouble() * 9.0D;
            panicEscapePosition = position().add(direction.scale(escapeDistance));
            panicLookAtPosition = danger;
            panicEscapeSpeed = 1.52D + random.nextDouble() * 0.24D;
            panicSprint = true;
            panicFleeUntilGameTime = now + 140L + random.nextInt(61);
            witnessSprintUntilGameTime = panicFleeUntilGameTime;
            getNavigation().stop();
            setSprinting(true);
            playSound(SoundEvents.VILLAGER_HURT, 0.85F, 0.72F + random.nextFloat() * 0.18F);
        }
    }

    private void broadcastCrimeReaction() {
        NpcPersonality personality = getPersonality();
        String key = switch (personality) {
            case NERVOUS, FRIENDLY -> "event.huhumn.crime_panic";
            case BOLD, CALM -> "event.huhumn.crime_callout";
            case CURIOUS, LAZY -> "event.huhumn.crime_shock";
        };
        Component reaction = Component.translatable(key, getNpcName());
        for (Player nearbyPlayer : level().players()) {
            if (nearbyPlayer.distanceToSqr(this) <= 24.0D * 24.0D) {
                nearbyPlayer.sendSystemMessage(reaction);
            }
        }
    }

    private void broadcastDeathReaction(HumanNpcEntity deceased, Player attacker, int familiarity) {
        NpcPersonality personality = getPersonality();
        String key;
        if (attacker != null && (personality == NpcPersonality.BOLD || familiarity >= 45)) key = "event.huhumn.death_accuse_";
        else if (familiarity >= 20) key = "event.huhumn.death_grief_";
        else if (personality == NpcPersonality.NERVOUS || personality == NpcPersonality.FRIENDLY) key = "event.huhumn.death_panic_";
        else key = "event.huhumn.death_shock_";
        int variant = 1 + random.nextInt(4);
        Component reaction = key.endsWith("panic_")
                ? Component.translatable(key + variant, getNpcName())
                : Component.translatable(key + variant, getNpcName(), deceased.getNpcName());

        // Deliver a single, localized line to nearby players; the event handler caps this at
        // two speakers per fatality so a large crowd does not flood the chat.
        for (Player nearbyPlayer : level().players()) {
            if (nearbyPlayer.distanceToSqr(this) <= 24.0D * 24.0D) {
                nearbyPlayer.sendSystemMessage(reaction);
            }
        }
    }

    /** A resident who discovers a body later can react and make an anonymous call. */
    private void witnessCorpseFound(HumanCorpseEntity corpse) {
        if (corpse == null || isCorpse() || isPoliceOfficer() || !isAlive() || level().isClientSide) return;
        long now = level().getGameTime();
        setTarget(null);
        followingPlayer = null;
        followUntilGameTime = Long.MIN_VALUE;
        deathShockPosition = corpse.position();
        Vec3 away = position().subtract(corpse.position());
        if (away.lengthSqr() < 1.0E-4D) {
            away = new Vec3(random.nextBoolean() ? 1.0D : -1.0D, 0.0D,
                    random.nextBoolean() ? 1.0D : -1.0D);
        }
        away = away.normalize();
        panicEscapePosition = position().add(away.scale(7.0D + random.nextDouble() * 5.0D));
        panicLookAtPosition = corpse.position();
        panicEscapeSpeed = 1.35D + random.nextDouble() * 0.18D;
        panicSprint = true;
        panicFleeUntilGameTime = now + 100L + random.nextInt(81);
        setSprinting(true);
        getNavigation().moveTo(panicEscapePosition.x, panicEscapePosition.y,
                panicEscapePosition.z, panicEscapeSpeed);
        if (corpse.claimPublicNotice()) {
            int variant = 1 + random.nextInt(4);
            Component line = Component.translatable("event.huhumn.corpse_found_" + variant,
                    getNpcName(), corpse.getNpcName());
            for (Player nearby : level().players()) {
                if (nearby.distanceToSqr(corpse) <= 28.0D * 28.0D) nearby.sendSystemMessage(line);
            }
            if (level() instanceof ServerLevel serverLevel) {
                PoliceManager.reportUnidentifiedCrime(serverLevel, corpse.position(), "murder");
            }
        }
    }

    private boolean isRetaliating() {
        return level().getGameTime() < angryUntilGameTime && getTarget() instanceof Player;
    }

    public boolean isActivelyFighting(Player player) {
        return player != null && isAlive() && getTarget() == player && isRetaliating();
    }

    public boolean isPoliceOfficer() {
        return entityData.get(POLICE_OFFICER);
    }

    public void setPoliceOfficer(boolean policeOfficer) {
        if (level().isClientSide) return;
        entityData.set(POLICE_OFFICER, policeOfficer);
        if (policeOfficer) {
            setPersistenceRequired();
        }
        if (getAttribute(Attributes.MOVEMENT_SPEED) != null) {
            getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(
                    policeOfficer ? POLICE_MOVEMENT_SPEED : getPersonality().movementSpeed());
        }
        if (policeOfficer && getAttribute(Attributes.ATTACK_DAMAGE) != null) {
            getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(3.0D);
        }
        updateInjuryMovementModifier();
    }

    public void beginPoliceInvestigation(BlockPos scene, int caseId) {
        if (level().isClientSide || !isPoliceOfficer() || scene == null || caseId <= 0) return;
        policeInvestigationPosition = scene.immutable();
        policeInvestigationCaseId = caseId;
        policeInvestigationUntilGameTime = level().getGameTime() + 2400L;
        policeInvestigationTicks = 0;
        policeInvestigationRepathDelay = 0;
        policePursuitUntilGameTime = Long.MIN_VALUE;
        setTarget(null);
        setSprinting(false);
    }

    public void finishPoliceInvestigation() {
        if (level().isClientSide) return;
        policeInvestigationPosition = null;
        policeInvestigationCaseId = 0;
        policeInvestigationUntilGameTime = Long.MIN_VALUE;
        policeInvestigationTicks = 0;
        policeInvestigationRepathDelay = 0;
        getNavigation().stop();
        if (!isRetaliating()) setSprinting(false);
    }

    public void beginPolicePursuit(Player suspect) {
        if (level().isClientSide || !isPoliceOfficer() || suspect == null || !suspect.isAlive()) return;
        finishPoliceInvestigation();
        policePursuitUntilGameTime = level().getGameTime() + 1200L;
        policeSurrenderTicks = 0;
        angryUntilGameTime = policePursuitUntilGameTime;
        setTarget(suspect);
        setLastHurtByPlayer(suspect);
        setSprinting(false);
    }

    /** Stops a pursuit without changing the officer's civilian identity or equipment. */
    public void endPolicePursuit() {
        if (level().isClientSide || !isPoliceOfficer()) return;
        if (getTarget() instanceof Player) setTarget(null);
        getNavigation().stop();
        setSprinting(false);
        angryUntilGameTime = 0L;
        policePursuitUntilGameTime = Long.MIN_VALUE;
        policeSurrenderTicks = 0;
    }

    /**
     * Reacts to a successful TaCZ shot heard nearby. This is separate from damage:
     * even a missed shot can make a crowd panic, while bullets and deaths remain owned
     * by TaCZ, Minecraft and Visceral.
     *
     * @return true only when this NPC sent a visible reaction line to nearby players.
     */
    public boolean reactToGunfire(LivingEntity shooter, boolean maySpeak) {
        if (level().isClientSide || !isAlive() || shooter == null || shooter == this
                || shooter.level() != level() || isPoliceOfficer() || isRetaliating()
                || entityData.get(KNOCKDOWN_TICKS) > 0) {
            return false;
        }

        long now = level().getGameTime();
        if (lastGunfireReactionGameTime != Long.MIN_VALUE
                && now >= lastGunfireReactionGameTime
                && now - lastGunfireReactionGameTime < 24L) {
            return false;
        }
        lastGunfireReactionGameTime = now;

        if (shooter instanceof Player playerShooter) {
            boolean visibleShooter = hasLineOfSight(shooter);
            recordSuspiciousActivity(playerShooter, visibleShooter ? 28 : 10, visibleShooter);
        }

        Vec3 away = position().subtract(shooter.position());
        away = new Vec3(away.x, 0.0D, away.z);
        if (away.lengthSqr() < 1.0E-4D) {
            away = new Vec3(random.nextBoolean() ? 1.0D : -1.0D, 0.0D,
                    random.nextBoolean() ? 1.0D : -1.0D);
        }
        away = away.normalize();
        Vec3 side = new Vec3(-away.z, 0.0D, away.x)
                .scale((random.nextDouble() - 0.5D) * 5.0D);

        String reactionKey;
        double escapeDistance;
        switch (getPersonality()) {
            case NERVOUS -> {
                escapeDistance = 22.0D;
                panicEscapeSpeed = 1.82D;
                panicSprint = true;
                reactionKey = "event.huhumn.gunfire_panic";
            }
            case FRIENDLY -> {
                escapeDistance = 19.0D;
                panicEscapeSpeed = 1.72D;
                panicSprint = true;
                reactionKey = "event.huhumn.gunfire_panic";
            }
            case CALM -> {
                escapeDistance = 16.0D;
                panicEscapeSpeed = 1.54D;
                panicSprint = true;
                reactionKey = "event.huhumn.gunfire_warning";
            }
            case BOLD -> {
                escapeDistance = 12.0D;
                panicEscapeSpeed = 1.36D;
                panicSprint = true;
                reactionKey = "event.huhumn.gunfire_warning";
            }
            case LAZY -> {
                escapeDistance = 9.0D;
                panicEscapeSpeed = 1.22D;
                panicSprint = true;
                reactionKey = "event.huhumn.gunfire_shock";
            }
            case CURIOUS -> {
                escapeDistance = 12.0D;
                panicEscapeSpeed = 1.42D;
                panicSprint = true;
                reactionKey = "event.huhumn.gunfire_shock";
            }
            default -> {
                escapeDistance = 10.0D;
                panicEscapeSpeed = 1.38D;
                panicSprint = true;
                reactionKey = "event.huhumn.gunfire_shock";
            }
        }

        panicEscapePosition = position().add(away.scale(escapeDistance)).add(side);
        panicLookAtPosition = shooter.position().add(0.0D, shooter.getBbHeight() * 0.65D, 0.0D);
        panicFleeUntilGameTime = now + 180L;
        if (panicSprint) setSprinting(true);
        getNavigation().stop();

        if (!maySpeak) return false;
        Component line = Component.translatable(reactionKey, getNpcName());
        boolean delivered = false;
        for (Player nearby : level().players()) {
            if (nearby.distanceToSqr(this) <= 24.0D * 24.0D) {
                nearby.sendSystemMessage(line);
                delivered = true;
            }
        }
        return delivered;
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
        recordSuspicion(memory, 85, true, level().getGameTime());
        angryUntilGameTime = level().getGameTime() + 240L;
        setTarget(player);
        setLastHurtByPlayer(player);
        player.sendSystemMessage(Component.translatable("interaction.huhumn.provoke", getNpcName()));
        player.playSound(SoundEvents.VILLAGER_NO, 0.8F, 0.75F);
        notifyNearbyWitnesses(player, "threat");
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
        // Both successful and failed attempts start the cooldown to prevent key-spam and farming.
        memory.lastRobberyTick = now;
        recordSuspicion(memory, 90, true, now);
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
            StreetRobberyRewards.Reward reward = StreetRobberyRewards.roll(random);
            player.sendSystemMessage(Component.translatable("interaction.huhumn.rob_success", getNpcName()));
            if (reward.credits() > 0 && player instanceof ServerPlayer serverPlayer) {
                int credited = CareerManager.awardStreetRobberyCredits(serverPlayer, reward.credits());
                player.sendSystemMessage(Component.translatable("interaction.huhumn.rob_reward_cash", credited));
            } else {
                ItemStack payment = reward.item().copy();
                if (reward.credits() > 0) {
                    payment = new ItemStack(Items.EMERALD, 1 + random.nextInt(2));
                }
                if (!player.getInventory().add(payment)) {
                    player.drop(payment, false);
                }
                player.sendSystemMessage(Component.translatable(
                        "interaction.huhumn.rob_reward_item", payment.getCount(), payment.getHoverName()));
            }
            player.playSound(SoundEvents.VILLAGER_YES, 0.8F, 0.8F);
            notifyNearbyWitnesses(player, "robbery");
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
            notifyNearbyWitnesses(player, "robbery");
        }
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (level().isClientSide) {
            return InteractionResult.SUCCESS;
        }

        if (isPoliceOfficer()) {
            showTalkBubble(Component.translatable("bubble.huhumn.police"));
            player.sendSystemMessage(Component.literal(getNpcName() + ": ")
                    .append(Component.translatable("dialogue.huhumn.police_officer")));
            return InteractionResult.CONSUME;
        }

        if (isSurrendering()) {
            showTalkBubble(Component.translatable("bubble.huhumn.surrender"));
            player.sendSystemMessage(Component.literal(getNpcName() + ": ")
                    .append(Component.translatable("dialogue.huhumn.npc_surrender")));
            return InteractionResult.CONSUME;
        }

        ItemStack heldItem = player.getItemInHand(hand);
        if (heldItem.is(Huhumn.WITNESS_ENVELOPE.get())) {
            return WitnessEnvelopeItem.interactWithResident(heldItem, player, this);
        }

        PlayerMemory memory = memoryFor(player.getUUID());
        boolean firstMeeting = memory.encounters == 0;
        boolean armed = isPlayerArmed(player);
        long now = level().getGameTime();
        boolean rapidRepeat = memory.lastInteractionTick != Long.MIN_VALUE
                && now >= memory.lastInteractionTick
                && now - memory.lastInteractionTick < 100L;

        // Relationship changes and new small-talk topics are throttled to one interaction per five seconds.
        if (memory.lastInteractionTick == Long.MIN_VALUE || now < memory.lastInteractionTick
                || now - memory.lastInteractionTick >= 100L) {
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
        Component dialogue = dialogueFor(player, memory, firstMeeting, armed, rapidRepeat);
        showTalkBubble(talkBubbleFor(player, memory, firstMeeting, armed, rapidRepeat));
        player.sendSystemMessage(Component.literal(npcName + ": ").append(dialogue));
        return InteractionResult.CONSUME;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        float healthBeforeImpact = getHealth();
        boolean damaged = super.hurt(source, amount);
        Player attacker = getPlayerAttacker(source);
        float appliedDamage = damaged && !level().isClientSide
                ? Math.max(0.0F, healthBeforeImpact - getHealth()) : 0.0F;
        boolean interruptedSurrender = damaged && !level().isClientSide
                && appliedDamage > 0.0F && isSurrendering();
        if (interruptedSurrender) clearSurrender();
        if (damaged && !level().isClientSide) {
            // Use health actually lost after vanilla armour/resistance processing. Raw incoming
            // damage would make protected NPCs limp or fall as if they took the full hit.
            if (appliedDamage >= 1.0F && !isDeadOrDying()) {
                applyImpactInjury(appliedDamage);
                tryKnockDown(appliedDamage, attacker);
            }
            if (source.getEntity() != null) {
                double dx = source.getEntity().getX() - getX();
                double dz = source.getEntity().getZ() - getZ();
                float incomingYaw = (float) (Math.atan2(dz, dx) * (180.0D / Math.PI));
                entityData.set(HIT_DIRECTION, Mth.wrapDegrees(incomingYaw - getYRot()));
            }
            entityData.set(HIT_STRENGTH, Mth.clamp(appliedDamage / 8.0F, 0.25F, 1.0F));
        }
        // Fatal hits are handled once by LivingDeathEvent. Processing them here as assaults
        // would penalize the same witnesses twice and produce duplicate crime reactions.
        if (damaged && !level().isClientSide && attacker != null && !isDeadOrDying()) {
            PlayerMemory memory = memoryFor(attacker.getUUID());
            int impact = Math.max(12, (int) Math.ceil(amount * 5.0F));
            memory.trust = clamp(memory.trust - impact, -100, 100);
            memory.fear = clamp(memory.fear + Math.max(20, (int) Math.ceil(amount * 7.0F)), 0, 100);
            memory.encounters = Math.max(1, memory.encounters);

            // A frightened, critically hurt civilian may surrender instead of counterattacking.
            // Witnesses still remember the assault even when the victim gives up.
            if (interruptedSurrender || !tryStartSurrender(attacker, appliedDamage, memory)) {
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
            }
            notifyNearbyWitnesses(attacker, "assault");
        }
        return damaged;
    }

    /**
     * Applies a bounded aftermath state after a real, non-lethal impact. It does not change
     * health or replace the entity: it only affects movement and the visible recovery animation.
     */
    private void applyImpactInjury(float appliedDamage) {
        float severity = Mth.clamp(appliedDamage / 8.0F, 0.22F, 1.0F);
        if (isKnockedDown()) severity = Math.max(severity, 0.72F);

        int duration = 100 + Mth.floor(severity * 130.0F) + random.nextInt(21);
        int currentTicks = entityData.get(INJURY_TICKS);
        int refreshedTicks = Math.max(currentTicks, duration);
        if (currentTicks > 0) refreshedTicks += 20;

        entityData.set(INJURY_TICKS, Math.min(MAX_INJURY_TICKS, refreshedTicks));
        entityData.set(INJURY_SEVERITY,
                Math.max(entityData.get(INJURY_SEVERITY), severity));
        updateInjuryMovementModifier();
    }

    /**
     * A transient attribute modifier avoids overwriting personality, police or other-mod base
     * movement values. It is reapplied from the bounded NBT state after a world reload.
     */
    private void updateInjuryMovementModifier() {
        if (level().isClientSide) return;
        var movementSpeed = getAttribute(Attributes.MOVEMENT_SPEED);
        if (movementSpeed == null) return;

        movementSpeed.removeModifier(INJURY_SPEED_MODIFIER_ID);
        int remainingTicks = entityData.get(INJURY_TICKS);
        float severity = entityData.get(INJURY_SEVERITY);
        if (remainingTicks > 0 && severity > 0.0F) {
            double penalty = Mth.clamp(0.12D + severity * 0.14D, 0.12D, 0.26D);
            movementSpeed.addTransientModifier(new AttributeModifier(
                    INJURY_SPEED_MODIFIER_ID, "Huhumn injury recovery",
                    -penalty, AttributeModifier.Operation.MULTIPLY_TOTAL));
        }
    }

    public boolean isInjured() {
        return entityData.get(INJURY_TICKS) > 0;
    }

    /** Visual limp strength fades during the final 2.5 seconds of recovery. */
    public float getInjuryBlend() {
        if (!isInjured()) return 0.0F;
        float fade = Mth.clamp(entityData.get(INJURY_TICKS) / 50.0F, 0.0F, 1.0F);
        return Mth.clamp(entityData.get(INJURY_SEVERITY) * fade, 0.0F, 1.0F);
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
            clearSurrender();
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

    /** Whether the civilian is currently holding a visible hands-up surrender pose. */
    public boolean isSurrendering() {
        return entityData.get(SURRENDER_TICKS) > 0;
    }

    private boolean tryStartSurrender(Player attacker, float appliedDamage, PlayerMemory memory) {
        if (attacker == null || !attacker.isAlive() || isPoliceOfficer()
                || isKnockedDown() || isDeadOrDying()) {
            return false;
        }
        float healthRatio = getHealth() / Math.max(1.0F, getMaxHealth());
        if (healthRatio > 0.52F && memory.fear < 65 && appliedDamage < 6.0F) {
            return false;
        }

        float temperament = switch (getPersonality()) {
            case NERVOUS -> 0.28F;
            case FRIENDLY -> 0.22F;
            case LAZY -> 0.17F;
            case CALM -> 0.12F;
            case CURIOUS -> 0.08F;
            case BOLD -> 0.025F;
        };
        float chance = temperament + memory.fear * 0.0035F
                + (1.0F - healthRatio) * 0.42F + (appliedDamage >= 6.0F ? 0.10F : 0.0F);
        if (random.nextFloat() >= Mth.clamp(chance, 0.04F, 0.92F)) {
            return false;
        }

        beginSurrender(attacker);
        return true;
    }

    private void beginSurrender(Player threat) {
        entityData.set(SURRENDER_TICKS, 100 + random.nextInt(61));
        surrenderLookAtPosition = threat.position().add(0.0D, threat.getBbHeight() * 0.65D, 0.0D);
        angryUntilGameTime = 0L;
        panicFleeUntilGameTime = Long.MIN_VALUE;
        witnessSprintUntilGameTime = Long.MIN_VALUE;
        followingPlayer = null;
        followUntilGameTime = Long.MIN_VALUE;
        setTarget(null);
        getNavigation().stop();
        setSprinting(false);
        setPose(Pose.CROUCHING);
        playSound(SoundEvents.VILLAGER_NO, 0.85F, 0.82F + random.nextFloat() * 0.12F);

        Component plea = Component.translatable("event.huhumn.npc_surrender", getNpcName());
        for (Player nearby : level().players()) {
            if (nearby.distanceToSqr(this) <= 24.0D * 24.0D) {
                nearby.sendSystemMessage(plea);
            }
        }
    }

    private void clearSurrender() {
        entityData.set(SURRENDER_TICKS, 0);
        if (!isKnockedDown()) {
            setPose(isInWaterOrBubble() ? Pose.SWIMMING : Pose.STANDING);
        }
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

    private BlockPos findRoutineDestination(NpcRoutine.Destination preferred) {
        if (!(level() instanceof ServerLevel serverLevel)) {
            return null;
        }

        return switch (preferred) {
            case HOME -> findClosestRoutinePoi(serverLevel, type -> type.is(PoiTypes.HOME));
            case WORK -> {
                BlockPos work = findClosestRoutinePoi(serverLevel,
                        type -> type.is(PoiTypeTags.ACQUIRABLE_JOB_SITE));
                yield work != null ? work : findClosestRoutinePoi(serverLevel,
                        type -> type.is(PoiTypes.MEETING));
            }
            case MEETING -> {
                BlockPos meeting = findClosestRoutinePoi(serverLevel,
                        type -> type.is(PoiTypes.MEETING));
                yield meeting != null ? meeting : findClosestRoutinePoi(serverLevel,
                        type -> type.is(PoiTypeTags.ACQUIRABLE_JOB_SITE));
            }
        };
    }

    /**
     * Finds the nearest already-indexed point of interest. The query never loads chunks
     * and does not reserve a villager ticket, so NPC travel cannot steal beds or workstations.
     */
    private BlockPos findClosestRoutinePoi(ServerLevel serverLevel,
                                           Predicate<Holder<PoiType>> typePredicate) {
        long now = level().getGameTime();
        return serverLevel.getPoiManager().findClosest(
                typePredicate,
                candidate -> serverLevel.hasChunkAt(candidate)
                        && (lastVisitedRoutinePoi == null
                        || now < lastVisitedRoutinePoiGameTime
                        || now - lastVisitedRoutinePoiGameTime >= ROUTINE_POI_REVISIT_TICKS
                        || !candidate.equals(lastVisitedRoutinePoi)),
                blockPosition(),
                ROUTINE_POI_SEARCH_RADIUS,
                PoiManager.Occupancy.ANY
        ).orElse(null);
    }

    private void rememberRoutinePoiVisit(BlockPos visited) {
        if (visited == null) return;
        lastVisitedRoutinePoi = visited.immutable();
        lastVisitedRoutinePoiGameTime = level().getGameTime();
        nextRoutineDestinationSearchTick = lastVisitedRoutinePoiGameTime
                + 2_400L + random.nextInt(2_400);
    }

    public boolean isWithinDailyActivityWindow() {
        return getRoutine().isActive(this.level().getDayTime());
    }

    private boolean shouldAvoidPlayer(Player player) {
        // A direct provocation overrides civilian avoidance for the short retaliation window.
        if (level().getGameTime() < angryUntilGameTime && getTarget() == player) {
            return false;
        }
        if (getPersonality().avoidsMonsters() && isPlayerArmed(player)) {
            return true;
        }
        if (isPoliceOfficer()) return false;
        PlayerMemory memory = this.playerMemories.get(player.getUUID());
        return memory != null && (memory.fear >= 55
                || getDecayedSuspicion(memory, level().getGameTime()) >= 70);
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

    private boolean hasPendingConversationFollowup(PlayerMemory memory, long now) {
        return !memory.lastConversationTopic.isBlank()
                && memory.lastConversationGameTime != Long.MIN_VALUE
                && now >= memory.lastConversationGameTime
                && now - memory.lastConversationGameTime >= 100L
                && now - memory.lastConversationGameTime <= 72_000L
                && memory.lastConversationFollowupGameTime <= memory.lastConversationGameTime;
    }

    private static boolean isRememberableContextTopic(String topic) {
        return "weather".equals(topic) || "time".equals(topic)
                || "routine".equals(topic) || "street".equals(topic);
    }

    private static boolean isValidConversationContext(String topic, String value) {
        return switch (topic) {
            case "weather" -> "rain".equals(value) || "storm".equals(value) || "clear".equals(value);
            case "time" -> "morning".equals(value) || "afternoon".equals(value)
                    || "evening".equals(value) || "night".equals(value);
            case "routine" -> "work".equals(value) || "home".equals(value) || "meeting".equals(value);
            case "street" -> "busy".equals(value) || "quiet".equals(value);
            case "relationship" -> "friendly".equals(value);
            default -> false;
        };
    }

    private Component conversationTopicLabel(PlayerMemory memory) {
        String key = switch (memory.lastConversationTopic) {
            case "weather" -> switch (memory.lastConversationContext) {
                case "rain" -> "dialogue.huhumn.topic.weather.rain";
                case "storm" -> "dialogue.huhumn.topic.weather.storm";
                case "clear" -> "dialogue.huhumn.topic.weather.clear";
                default -> "dialogue.huhumn.topic.relationship.friendly";
            };
            case "time" -> switch (memory.lastConversationContext) {
                case "morning" -> "dialogue.huhumn.topic.time.morning";
                case "afternoon" -> "dialogue.huhumn.topic.time.afternoon";
                case "evening" -> "dialogue.huhumn.topic.time.evening";
                case "night" -> "dialogue.huhumn.topic.time.night";
                default -> "dialogue.huhumn.topic.relationship.friendly";
            };
            case "routine" -> switch (memory.lastConversationContext) {
                case "work" -> "dialogue.huhumn.topic.routine.work";
                case "home" -> "dialogue.huhumn.topic.routine.home";
                case "meeting" -> "dialogue.huhumn.topic.routine.meeting";
                default -> "dialogue.huhumn.topic.relationship.friendly";
            };
            case "street" -> switch (memory.lastConversationContext) {
                case "busy" -> "dialogue.huhumn.topic.street.busy";
                case "quiet" -> "dialogue.huhumn.topic.street.quiet";
                default -> "dialogue.huhumn.topic.relationship.friendly";
            };
            case "relationship" -> "dialogue.huhumn.topic.relationship.friendly";
            default -> "dialogue.huhumn.topic.relationship.friendly";
        };
        return Component.translatable(key);
    }

    private ConversationContext chooseConversationContext(PlayerMemory memory) {
        List<ConversationContext> choices = new ArrayList<>();
        String weather = level().isThundering() ? "storm"
                : level().isRaining() ? "rain" : "clear";
        choices.add(new ConversationContext("weather", weather));

        long dayTime = Math.floorMod(level().getDayTime(), 24_000L);
        String time = dayTime < 6_000L ? "morning"
                : dayTime < 12_000L ? "afternoon"
                : dayTime < 13_000L ? "evening" : "night";
        choices.add(new ConversationContext("time", time));

        String routine = switch (getRoutine().destinationAt(level().getDayTime())) {
            case HOME -> "home";
            case WORK -> "work";
            case MEETING -> "meeting";
        };
        choices.add(new ConversationContext("routine", routine));

        // This bounded query runs only when a player starts a conversation, never in the NPC tick loop.
        int nearbyResidents = level().getEntitiesOfClass(HumanNpcEntity.class,
                getBoundingBox().inflate(12.0D, 4.0D, 12.0D),
                other -> other != this && other.isAlive()
                        && !other.isAmbientPopulation() && !other.isPoliceOfficer()).size();
        choices.add(new ConversationContext("street", nearbyResidents >= 4 ? "busy" : "quiet"));

        choices.removeIf(choice -> choice.topic().equals(memory.lastConversationTopic));
        if (choices.isEmpty()) {
            choices.add(new ConversationContext("weather", weather));
            choices.add(new ConversationContext("time", time));
            choices.add(new ConversationContext("routine", routine));
            choices.add(new ConversationContext("street", nearbyResidents >= 4 ? "busy" : "quiet"));
        }
        return choices.get(random.nextInt(choices.size()));
    }

    private void rememberConversationContext(PlayerMemory memory, String topic, String value, long now) {
        if (!isValidConversationContext(topic, value)) return;
        memory.lastConversationTopic = topic;
        memory.lastConversationContext = value;
        memory.lastConversationGameTime = now;
        memory.lastConversationFollowupGameTime = Long.MIN_VALUE;
    }

    private Component dialogueFor(Player player, PlayerMemory memory, boolean firstMeeting,
                                  boolean armed, boolean rapidRepeat) {
        long now = level().getGameTime();
        if (!memory.lastMurderedNpcName.isBlank()
                && memory.lastMurderWitnessedGameTime != Long.MIN_VALUE
                && now >= memory.lastMurderWitnessedGameTime
                && now - memory.lastMurderWitnessedGameTime <= 72000L) {
            return Component.translatable("dialogue.huhumn.murder_witness",
                    memory.lastMurderedNpcName);
        }
        if (memory.lastWitnessedCrimeGameTime != Long.MIN_VALUE
                && now >= memory.lastWitnessedCrimeGameTime
                && now - memory.lastWitnessedCrimeGameTime <= 72000L
                && !memory.lastWitnessedCrimeType.isBlank()) {
            String dialoguePrefix = memory.lastWitnessedCrimeWasRumor
                    ? "dialogue.huhumn.heard_" : "dialogue.huhumn.witnessed_";
            String rememberedCrimeDialogue = switch (memory.lastWitnessedCrimeType) {
                case "assault" -> dialoguePrefix + "assault";
                case "robbery" -> dialoguePrefix + "robbery";
                case "threat" -> dialoguePrefix + "threat";
                case "murder" -> memory.lastWitnessedCrimeWasRumor
                        ? "dialogue.huhumn.heard_murder" : "";
                default -> "";
            };
            if (!rememberedCrimeDialogue.isBlank()) {
                if ("murder".equals(memory.lastWitnessedCrimeType)) {
                    return Component.translatable(rememberedCrimeDialogue,
                            memory.lastRumoredMurderNpcName);
                }
                return Component.translatable(rememberedCrimeDialogue);
            }
        }
        int suspicion = getDecayedSuspicion(memory, now);
        if (!memory.recognizedPlayer) {
            if (suspicion >= 70) {
                return Component.translatable("dialogue.huhumn.suspicion_alarmed");
            }
            if (suspicion >= 40) {
                return Component.translatable("dialogue.huhumn.suspicion_suspicious");
            }
            if (suspicion >= 15) {
                return Component.translatable("dialogue.huhumn.suspicion_watchful");
            }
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
        if (armed) {
            return Component.translatable("dialogue.huhumn.armed."
                    + getPersonality().name().toLowerCase(java.util.Locale.ROOT));
        }
        if (rapidRepeat) {
            return Component.translatable("dialogue.huhumn.repeat."
                    + getPersonality().name().toLowerCase(java.util.Locale.ROOT));
        }
        if (hasPendingConversationFollowup(memory, now)) {
            memory.lastConversationFollowupGameTime = now;
            return Component.translatable("dialogue.huhumn.followup."
                    + getPersonality().name().toLowerCase(java.util.Locale.ROOT),
                    conversationTopicLabel(memory));
        }
        if (memory.trust >= 35 && memory.lastConversationTopic.isBlank()) {
            rememberConversationContext(memory, "relationship", "friendly", now);
            return Component.translatable("dialogue.huhumn.trust."
                    + getPersonality().name().toLowerCase(java.util.Locale.ROOT));
        }
        if (isWearingStreetDisguise(player)) {
            return Component.translatable("dialogue.huhumn.outfit_disguise");
        }
        if (player.getItemBySlot(EquipmentSlot.HEAD).is(Huhumn.URBAN_MASK.get())) {
            return Component.translatable("dialogue.huhumn.outfit_mask");
        }
        if (player.getItemBySlot(EquipmentSlot.HEAD).is(Huhumn.GAMBLER_HAT.get())) {
            return Component.translatable("dialogue.huhumn.outfit_gambler_hat");
        }
        if (player.getItemBySlot(EquipmentSlot.HEAD).is(Huhumn.CITY_CAP.get())) {
            return Component.translatable("dialogue.huhumn.outfit_city_cap");
        }
        if (firstMeeting) {
            memory.lastConversationGameTime = now;
            return Component.translatable("dialogue.huhumn.first."
                    + getPersonality().name().toLowerCase(java.util.Locale.ROOT));
        }
        ConversationContext selected = chooseConversationContext(memory);
        rememberConversationContext(memory, selected.topic(), selected.value(), now);
        return Component.translatable("dialogue.huhumn.context."
                + selected.topic() + "."
                + getPersonality().name().toLowerCase(java.util.Locale.ROOT),
                conversationTopicLabel(memory));
    }

    private Component talkBubbleFor(Player player, PlayerMemory memory,
                                    boolean firstMeeting, boolean armed, boolean rapidRepeat) {
        long now = level().getGameTime();
        if (!memory.lastMurderedNpcName.isBlank()
                && memory.lastMurderWitnessedGameTime != Long.MIN_VALUE
                && now >= memory.lastMurderWitnessedGameTime
                && now - memory.lastMurderWitnessedGameTime <= 72000L) {
            return Component.translatable("bubble.huhumn.murder_witness");
        }
        if (memory.lastWitnessedCrimeGameTime != Long.MIN_VALUE
                && now >= memory.lastWitnessedCrimeGameTime
                && now - memory.lastWitnessedCrimeGameTime <= 72000L
                && !memory.lastWitnessedCrimeType.isBlank()) {
            String prefix = memory.lastWitnessedCrimeWasRumor
                    ? "bubble.huhumn.heard_" : "bubble.huhumn.witnessed_";
            String key = switch (memory.lastWitnessedCrimeType) {
                case "assault" -> prefix + "assault";
                case "robbery" -> prefix + "robbery";
                case "threat" -> prefix + "threat";
                case "murder" -> memory.lastWitnessedCrimeWasRumor
                        ? "bubble.huhumn.heard_murder" : "";
                default -> "";
            };
            if (!key.isBlank()) {
                if ("murder".equals(memory.lastWitnessedCrimeType)) {
                    return Component.translatable(key, memory.lastRumoredMurderNpcName);
                }
                return Component.translatable(key);
            }
        }

        int suspicion = getDecayedSuspicion(memory, now);
        if (!memory.recognizedPlayer) {
            if (suspicion >= 70) return Component.translatable("bubble.huhumn.suspicion_alarmed");
            if (suspicion >= 40) return Component.translatable("bubble.huhumn.suspicion_suspicious");
            if (suspicion >= 15) return Component.translatable("bubble.huhumn.suspicion_watchful");
        }
        if (memory.fear >= 65) {
            return Component.translatable(armed
                    ? "bubble.huhumn.fear_armed" : "bubble.huhumn.fear_memory");
        }
        if (memory.trust <= -35) return Component.translatable("bubble.huhumn.distrust");

        SocialMemory rememberedLoss = socialMemories.values().stream()
                .filter(loss -> loss.grief >= 25 && !loss.lastDeathName.isBlank())
                .max(Comparator.comparingInt(loss -> loss.grief))
                .orElse(null);
        if (rememberedLoss != null) return Component.translatable("bubble.huhumn.grief");
        if (armed) {
            return Component.translatable("bubble.huhumn.armed."
                    + getPersonality().name().toLowerCase(java.util.Locale.ROOT));
        }
        if (rapidRepeat) {
            return Component.translatable("bubble.huhumn.repeat."
                    + getPersonality().name().toLowerCase(java.util.Locale.ROOT));
        }
        if (memory.lastConversationFollowupGameTime == now) {
            return Component.translatable("bubble.huhumn.followup");
        }
        if (memory.lastConversationGameTime == now
                && isRememberableContextTopic(memory.lastConversationTopic)) {
            return Component.translatable("bubble.huhumn.context." + memory.lastConversationTopic);
        }
        if (memory.trust >= 35 && "relationship".equals(memory.lastConversationTopic)) {
            return Component.translatable("bubble.huhumn.trust."
                    + getPersonality().name().toLowerCase(java.util.Locale.ROOT));
        }
        if (isWearingStreetDisguise(player)) return Component.translatable("bubble.huhumn.outfit_disguise");
        if (player.getItemBySlot(EquipmentSlot.HEAD).is(Huhumn.URBAN_MASK.get())) {
            return Component.translatable("bubble.huhumn.outfit_mask");
        }
        if (player.getItemBySlot(EquipmentSlot.HEAD).is(Huhumn.GAMBLER_HAT.get())) {
            return Component.translatable("bubble.huhumn.outfit_gambler_hat");
        }
        if (player.getItemBySlot(EquipmentSlot.HEAD).is(Huhumn.CITY_CAP.get())) {
            return Component.translatable("bubble.huhumn.outfit_city_cap");
        }
        String group = firstMeeting ? "first" : "repeat";
        return Component.translatable("bubble.huhumn." + group + "."
                + getPersonality().name().toLowerCase(java.util.Locale.ROOT));
    }

    private boolean isWearingStreetDisguise(Player player) {
        return player != null
                && player.getItemBySlot(EquipmentSlot.HEAD).is(Huhumn.URBAN_MASK.get())
                && (player.getItemBySlot(EquipmentSlot.CHEST).is(Huhumn.URBAN_HOODIE.get())
                    || player.getItemBySlot(EquipmentSlot.CHEST).is(Huhumn.UNDERCOVER_JACKET.get()));
    }

    /**
     * Occasionally greets a visible passer-by with the same personality- and memory-aware
     * short line used by direct interaction. It never writes to chat, does not create a
     * persistent player-memory entry, and yields to danger, conversation and other actions.
     */
    private void tickAmbientGreeting() {
        long now = level().getGameTime();
        if (tickCount % 40 != 0 || now < nextAmbientGreetingGameTime || hasTalkBubble()
                || isPoliceOfficer() || !isAlive() || isKnockedDown() || isSurrendering()
                || isRetaliating() || isSociallyTalking() || isSmoking() || isBenchResting()
                || isSprinting() || getTarget() != null || followingPlayer != null
                || hurtTime > 0 || !onGround() || isInWaterOrBubble()) {
            return;
        }
        Player nearby = level().getNearestPlayer(this, 5.0D);
        if (nearby == null || !nearby.isAlive() || nearby.isSpectator()
                || nearby.isShiftKeyDown() || distanceToSqr(nearby) > 25.0D
                || !hasLineOfSight(nearby)) {
            return;
        }
        // Reuse existing trust, fear, suspicion, disguise and first/return-visit dialogue.
        // A temporary empty memory avoids filling the saved-memory list just by walking past.
        PlayerMemory memory = playerMemories.get(nearby.getUUID());
        if (memory == null) memory = new PlayerMemory();
        boolean firstMeeting = memory.encounters == 0;
        showTalkBubble(talkBubbleFor(nearby, memory, firstMeeting, isPlayerArmed(nearby), false));
        nextAmbientGreetingGameTime = now + 1_800L + random.nextInt(1_800);
        getLookControl().setLookAt(nearby, 28.0F, 28.0F);
    }

    private void showTalkBubble(Component text) {
        if (level().isClientSide || text == null) return;
        entityData.set(TALK_BUBBLE_TEXT, text);
        entityData.set(TALK_BUBBLE_VISIBLE, true);
        talkBubbleUntilGameTime = level().getGameTime() + 70L;
    }

    private void tickTalkBubble() {
        if (talkBubbleUntilGameTime != Long.MIN_VALUE
                && level().getGameTime() >= talkBubbleUntilGameTime) {
            entityData.set(TALK_BUBBLE_VISIBLE, false);
            entityData.set(TALK_BUBBLE_TEXT, Component.empty());
            talkBubbleUntilGameTime = Long.MIN_VALUE;
        }
    }

    public boolean hasTalkBubble() {
        return entityData.get(TALK_BUBBLE_VISIBLE);
    }

    public Component getTalkBubbleText() {
        return entityData.get(TALK_BUBBLE_TEXT);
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

    /**
     * Adds awareness of a suspicious event to this NPC's persistent memory.
     * Recognition is only set for direct, visible encounters; distant gunshots and rumours
     * build suspicion but do not magically reveal the player's identity.
     */
    public void recordSuspiciousActivity(Player player, int amount, boolean clearlyIdentified) {
        if (level().isClientSide || player == null || !player.isAlive()
                || player.level() != level() || isPoliceOfficer()) return;

        int adjustedAmount = Math.max(0, amount);
        int rank = CareerProgression.rankIndex(CareerManager.getExperience(player));
        if (!clearlyIdentified && player.isShiftKeyDown() && rank >= 1) {
            adjustedAmount = Math.round(adjustedAmount * 0.75F);
        }
        if (!clearlyIdentified && rank >= 4) {
            adjustedAmount = Math.round(adjustedAmount * 0.90F);
        }
        recordSuspicion(memoryFor(player.getUUID()), adjustedAmount,
                clearlyIdentified, level().getGameTime());
    }

    private void recordSuspicion(PlayerMemory memory, int amount, boolean clearlyIdentified, long now) {
        int current = getDecayedSuspicion(memory, now);
        memory.suspicion = clamp(current + Math.max(0, amount), 0, 100);
        memory.lastSuspicionEventTick = now;
        memory.lastSuspicionUpdateTick = now;
        if (clearlyIdentified) {
            memory.recognizedPlayer = true;
            memory.lastIdentifiedTick = now;
            memory.suspicion = 100;
        }
    }

    private int getDecayedSuspicion(PlayerMemory memory, long now) {
        if (memory.lastSuspicionUpdateTick == Long.MIN_VALUE || now < memory.lastSuspicionUpdateTick) {
            memory.lastSuspicionUpdateTick = now;
            return memory.suspicion;
        }
        long elapsed = now - memory.lastSuspicionUpdateTick;
        long decaySteps = elapsed / 60L;
        if (decaySteps > 0L) {
            memory.suspicion = Math.max(0, memory.suspicion - (int) Math.min(100L, decaySteps));
            memory.lastSuspicionUpdateTick += decaySteps * 60L;
        }
        return memory.suspicion;
    }

    public int getSuspicionOf(Player player) {
        if (player == null || player.level() != level()) return 0;
        PlayerMemory memory = playerMemories.get(player.getUUID());
        return memory == null ? 0 : getDecayedSuspicion(memory, level().getGameTime());
    }

    public SuspicionStage getSuspicionStage(Player player) {
        PlayerMemory memory = player == null ? null : playerMemories.get(player.getUUID());
        if (memory == null || player.level() != level()) return SuspicionStage.UNAWARE;
        if (memory.recognizedPlayer) return SuspicionStage.IDENTIFIED;
        int value = getDecayedSuspicion(memory, level().getGameTime());
        if (value >= 70) return SuspicionStage.ALARMED;
        if (value >= 40) return SuspicionStage.SUSPICIOUS;
        if (value >= 15) return SuspicionStage.WATCHFUL;
        return SuspicionStage.UNAWARE;
    }

    /**
     * A discreet envelope can soften a civilian's second-hand murder rumour.
     * It never changes a first-hand identification: a face the resident recognized
     * remains remembered permanently, even when the player offers money.
     */
    public boolean acceptWitnessEnvelope(Player player) {
        if (level().isClientSide || player == null || !player.isAlive()
                || player.level() != level() || !isAlive() || isPoliceOfficer()
                || !player.isCrouching() || player.distanceToSqr(this) > 16.0D
                || getTarget() != null || isSurrendering() || isKnockedDown()) {
            return false;
        }
        PlayerMemory memory = playerMemories.get(player.getUUID());
        if (memory == null || memory.recognizedPlayer || !memory.lastWitnessedCrimeWasRumor
                || !"murder".equals(memory.lastWitnessedCrimeType)
                || memory.lastWitnessedCrimeGameTime == Long.MIN_VALUE) return false;
        long now = level().getGameTime();
        long elapsed = now - memory.lastWitnessedCrimeGameTime;
        if (elapsed < 0L || elapsed > 24_000L) return false;
        int currentSuspicion = getDecayedSuspicion(memory, now);
        if (currentSuspicion < 4) return false;
        memory.suspicion = Math.max(0, currentSuspicion - 22);
        memory.lastSuspicionUpdateTick = now;
        memory.lastWitnessedCrimeWasRumor = false;
        memory.lastWitnessedCrimeType = "";
        memory.lastWitnessedCrimeGameTime = Long.MIN_VALUE;
        memory.lastRumoredMurderNpcName = "";
        memory.trust = clamp(memory.trust + 10, -100, 100);
        memory.fear = clamp(memory.fear - 8, 0, 100);
        return true;
    }

    public boolean hasIdentifiedPlayerSince(Player player, long sinceGameTime) {
        if (player == null || player.level() != level()) return false;
        PlayerMemory memory = playerMemories.get(player.getUUID());
        return memory != null && memory.recognizedPlayer
                && memory.lastIdentifiedTick != Long.MIN_VALUE
                && memory.lastIdentifiedTick >= sinceGameTime;
    }

    public boolean hasRecentSuspicionOf(Player player, long sinceGameTime, int minimumLevel) {
        if (player == null || player.level() != level()) return false;
        PlayerMemory memory = playerMemories.get(player.getUUID());
        return memory != null
                && memory.lastSuspicionEventTick >= sinceGameTime
                && getDecayedSuspicion(memory, level().getGameTime()) >= clamp(minimumLevel, 0, 100);
    }

    public String getNpcName() {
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
        this.entityData.define(INJURY_TICKS, 0);
        this.entityData.define(INJURY_SEVERITY, 0.0F);
        this.entityData.define(POLICE_OFFICER, false);
        this.entityData.define(SMOKING, false);
        this.entityData.define(SURRENDER_TICKS, 0);
        this.entityData.define(BENCH_RESTING, false);
        this.entityData.define(SOCIAL_TALKING, false);
        this.entityData.define(TALK_BUBBLE_TEXT, Component.empty());
        this.entityData.define(TALK_BUBBLE_VISIBLE, false);
    }

    private void generateIdentity() {
        this.entityData.set(APPEARANCE_SEED, this.random.nextInt());
        this.entityData.set(HEIGHT_SCALE, NpcAgeGroup.heightScaleFromSeed(getAppearanceSeed()));
        cachedAppearance = null;
        cachedAppearanceSeed = Integer.MIN_VALUE;
        this.entityData.set(GENDER, this.random.nextInt(2));
        this.entityData.set(PERSONALITY, (byte) this.random.nextInt(NpcPersonality.values().length));
        setCustomName(Component.literal(NpcNameGenerator.generate(getAppearanceSeed(), isFemale())));
    }

    public NpcAgeGroup getAgeGroup() {
        return NpcAgeGroup.fromSeed(getAppearanceSeed());
    }

    public boolean isSanitationWorker() {
        // This worker only cleans Huhumn's legacy static bodies. Visceral owns the
        // physical body lifecycle when present, so spawning a second cleanup system is pointless.
        return !VisceralCompat.shouldDelegateNpcBodies()
                && !isPoliceOfficer() && Math.floorMod(getAppearanceSeed() >>> 7, 100) < 3;
    }

    public boolean isCorpse() { return false; }

    protected void tickCorpseState() {
        // Overridden by HumanCorpseEntity.
    }

    /** Copies immutable identity data into a body entity without copying its memories or AI. */
    public void copyIdentityFrom(HumanNpcEntity source) {
        if (source == null || level().isClientSide) return;
        entityData.set(HEIGHT_SCALE, source.getHeightScale());
        entityData.set(APPEARANCE_SEED, source.getAppearanceSeed());
        entityData.set(GENDER, source.entityData.get(GENDER));
        entityData.set(PERSONALITY, source.entityData.get(PERSONALITY));
        cachedAppearance = null;
        cachedAppearanceSeed = Integer.MIN_VALUE;
        setPoliceOfficer(source.isPoliceOfficer());
        setCustomName(source.getCustomName());
        setItemSlot(EquipmentSlot.HEAD, source.getItemBySlot(EquipmentSlot.HEAD).copy());
        setItemSlot(EquipmentSlot.CHEST, source.getItemBySlot(EquipmentSlot.CHEST).copy());
        setItemSlot(EquipmentSlot.LEGS, source.getItemBySlot(EquipmentSlot.LEGS).copy());
        setItemSlot(EquipmentSlot.FEET, source.getItemBySlot(EquipmentSlot.FEET).copy());
        setPersistenceRequired();
        refreshDimensions();
    }

    public float getHeightScale() {
        return this.entityData.get(HEIGHT_SCALE);
    }

    /** Returns the immutable seed-derived appearance, cached for this entity instance. */
    public NpcAppearance getAppearance() {
        int seed = getAppearanceSeed();
        if (cachedAppearance == null || cachedAppearanceSeed != seed) {
            cachedAppearance = NpcAppearance.fromSeed(seed);
            cachedAppearanceSeed = seed;
        }
        return cachedAppearance;
    }

    /** Deterministic, subtle body-width variation kept consistent with the rendered model. */
    public float getBodyWidthScale() {
        return getAppearance().bodyType().widthScale();
    }

    public int getAppearanceSeed() {
        return this.entityData.get(APPEARANCE_SEED);
    }

    /** A stable minority of civilians have this purely cosmetic idle habit. */
    public boolean isSmoker() {
        return !isPoliceOfficer() && Math.floorMod(getAppearanceSeed(), 100) < 14;
    }

    public boolean isSmoking() {
        return entityData.get(SMOKING);
    }

    public boolean isBenchResting() {
        return entityData.get(BENCH_RESTING);
    }

    public boolean isSociallyTalking() {
        return entityData.get(SOCIAL_TALKING);
    }

    public boolean isBenchRestingAt(BlockPos pos) {
        return isBenchResting() && pos != null && pos.equals(benchRestPosition);
    }

    private void setBenchResting(boolean resting) {
        entityData.set(BENCH_RESTING, resting);
    }

    private void setSmoking(boolean smoking) {
        entityData.set(SMOKING, smoking);
    }

    /** Stable daily schedule derived from the NPC's saved look and personality. */
    public NpcRoutine getRoutine() {
        NpcAppearance appearance = getAppearance();
        return NpcRoutine.fromAppearance(appearance.bodyType().ordinal(),
                appearance.hairStyle(), appearance.outfitVariant(),
                getPersonality().ordinal(), isFemale());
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
    /**
     * Temporary movement goal for a crowd reacting to nearby gunfire. The timer is short and
     * local; it never creates a target or starts a fight merely because a shot was heard.
     */
    private final class PanicFleeGoal extends Goal {
        private int repathDelay;

        private PanicFleeGoal() {
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            return panicFleeUntilGameTime > level().getGameTime()
                    && isAlive() && !isPoliceOfficer() && !isRetaliating()
                    && !isSurrendering() && entityData.get(KNOCKDOWN_TICKS) <= 0;
        }

        @Override
        public boolean canContinueToUse() {
            return panicFleeUntilGameTime > level().getGameTime()
                    && isAlive() && !isPoliceOfficer() && !isRetaliating()
                    && entityData.get(KNOCKDOWN_TICKS) <= 0;
        }

        @Override
        public void start() {
            repathDelay = 0;
            if (panicSprint) setSprinting(true);
        }

        @Override
        public void tick() {
            getLookControl().setLookAt(panicLookAtPosition.x,
                    panicLookAtPosition.y, panicLookAtPosition.z, 30.0F, 30.0F);
            if (repathDelay-- <= 0 || !getNavigation().isInProgress()) {
                getNavigation().moveTo(panicEscapePosition.x, panicEscapePosition.y,
                        panicEscapePosition.z, panicEscapeSpeed);
                repathDelay = 10;
            }
        }

        @Override
        public void stop() {
            if (isRetaliating()) {
                panicFleeUntilGameTime = Long.MIN_VALUE;
            }
            if (!isRetaliating()
                    && level().getGameTime() >= witnessSprintUntilGameTime
                    && level().getGameTime() >= panicFleeUntilGameTime) {
                setSprinting(false);
            }
            if (level().getGameTime() >= panicFleeUntilGameTime) {
                panicFleeUntilGameTime = Long.MIN_VALUE;
            }
        }
    }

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
            if (isSurrendering() || !isRetaliating()
                    || !(HumanNpcEntity.this.getTarget() instanceof Player player)
                    || !player.isAlive() || player.isSpectator()) {
                target = null;
                return false;
            }
            target = player;
            return true;
        }

        @Override
        public boolean canContinueToUse() {
            return !isSurrendering() && target != null && target.isAlive() && !target.isSpectator()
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

            // A visibly surrendering, unarmed suspect is not struck while the officer secures the arrest.
            if (isPoliceOfficer() && target.isShiftKeyDown()
                    && target.getMainHandItem().isEmpty() && target.getOffhandItem().isEmpty()
                    && distanceToSqr(target) <= 16.0D && hasLineOfSight(target)) {
                getNavigation().stop();
                windupTicks = 0;
                return;
            }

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
            double movementSpeed = isPoliceOfficer()
                    ? POLICE_MOVEMENT_SPEED : getPersonality().movementSpeed();
            getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(movementSpeed);
        }
        updateInjuryMovementModifier();
    }

    @Override
    public EntityDimensions getDimensions(Pose pose) {
        // Preserve the vanilla player proportions with only subtle identity-based width and height variation.
        return super.getDimensions(pose).scale(getBodyWidthScale(), getHeightScale());
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (APPEARANCE_SEED.equals(key)) {
            cachedAppearance = null;
            cachedAppearanceSeed = Integer.MIN_VALUE;
        }
        if (HEIGHT_SCALE.equals(key) || APPEARANCE_SEED.equals(key)) {
            this.refreshDimensions();
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        // The smoking cigarette is only a temporary visual prop. Persist the original hand item instead.
        boolean wasSmoking = isSmoking();
        ItemStack temporaryCigarette = ItemStack.EMPTY;
        if (wasSmoking) {
            temporaryCigarette = getItemBySlot(EquipmentSlot.MAINHAND).copy();
            setItemSlot(EquipmentSlot.MAINHAND, mainHandBeforeSmoking.copy());
        }
        super.addAdditionalSaveData(tag);
        if (wasSmoking && !temporaryCigarette.isEmpty()) {
            setItemSlot(EquipmentSlot.MAINHAND, temporaryCigarette);
        }
        tag.putFloat("HeightScale", getHeightScale());
        tag.putInt("HeightProfileVersion", 1);
        tag.putInt("AppearanceSeed", getAppearanceSeed());
        tag.putInt("Gender", this.entityData.get(GENDER));
        tag.putByte("Personality", this.entityData.get(PERSONALITY));
        tag.putInt("KnockdownTicks", entityData.get(KNOCKDOWN_TICKS));
        tag.putInt("SurrenderTicks", entityData.get(SURRENDER_TICKS));
        if (isSurrendering()) {
            tag.putDouble("SurrenderLookX", surrenderLookAtPosition.x);
            tag.putDouble("SurrenderLookY", surrenderLookAtPosition.y);
            tag.putDouble("SurrenderLookZ", surrenderLookAtPosition.z);
        }
        tag.putInt("InjuryTicks", entityData.get(INJURY_TICKS));
        tag.putFloat("InjurySeverity", entityData.get(INJURY_SEVERITY));
        tag.putBoolean("AmbientPopulation", ambientPopulation);
        // A seated resident is restored on the ground in front of the bench after a reload;
        // the transient no-gravity pose must never survive a chunk save as a floating NPC.
        tag.putBoolean("BenchResting", isBenchResting());
        if (isBenchResting() && benchRestApproachPosition != null) {
            tag.putInt("BenchRestApproachX", benchRestApproachPosition.getX());
            tag.putInt("BenchRestApproachY", benchRestApproachPosition.getY());
            tag.putInt("BenchRestApproachZ", benchRestApproachPosition.getZ());
        }
        tag.putBoolean("PoliceOfficer", isPoliceOfficer());
        if (policeInvestigationPosition != null && policeInvestigationCaseId > 0) {
            tag.putInt("PoliceInvestigationCaseId", policeInvestigationCaseId);
            tag.putInt("PoliceInvestigationX", policeInvestigationPosition.getX());
            tag.putInt("PoliceInvestigationY", policeInvestigationPosition.getY());
            tag.putInt("PoliceInvestigationZ", policeInvestigationPosition.getZ());
            tag.putLong("PoliceInvestigationUntil", policeInvestigationUntilGameTime);
            tag.putInt("PoliceInvestigationTicks", policeInvestigationTicks);
        }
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
            memoryTag.putLong("LastWitnessedCrimeGameTime", entry.getValue().lastWitnessedCrimeGameTime);
            memoryTag.putString("LastWitnessedCrimeType", entry.getValue().lastWitnessedCrimeType);
            memoryTag.putBoolean("LastWitnessedCrimeWasRumor", entry.getValue().lastWitnessedCrimeWasRumor);
            memoryTag.putString("LastMurderedNpcName", entry.getValue().lastMurderedNpcName);
            memoryTag.putLong("LastMurderWitnessedGameTime",
                    entry.getValue().lastMurderWitnessedGameTime);
            memoryTag.putString("LastRumoredMurderNpcName",
                    entry.getValue().lastRumoredMurderNpcName);
            memoryTag.putInt("Suspicion", entry.getValue().suspicion);
            memoryTag.putLong("LastSuspicionUpdateTick", entry.getValue().lastSuspicionUpdateTick);
            memoryTag.putLong("LastSuspicionEventTick", entry.getValue().lastSuspicionEventTick);
            memoryTag.putLong("LastIdentifiedTick", entry.getValue().lastIdentifiedTick);
            memoryTag.putBoolean("RecognizedPlayer", entry.getValue().recognizedPlayer);
            memoryTag.putString("LastConversationTopic", entry.getValue().lastConversationTopic);
            memoryTag.putString("LastConversationContext", entry.getValue().lastConversationContext);
            memoryTag.putLong("LastConversationGameTime", entry.getValue().lastConversationGameTime);
            memoryTag.putLong("LastConversationFollowupGameTime",
                    entry.getValue().lastConversationFollowupGameTime);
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
            social.add(socialTag);
        }
        tag.put("SocialMemories", social);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        boolean wasBenchResting = tag.getBoolean("BenchResting");
        if (wasBenchResting) setNoGravity(false);
        setBenchResting(false);
        benchRestPosition = null;
        benchRestApproachPosition = null;
        if (wasBenchResting) {
            if (tag.contains("BenchRestApproachX") && tag.contains("BenchRestApproachY")
                    && tag.contains("BenchRestApproachZ")) {
                BlockPos approach = new BlockPos(tag.getInt("BenchRestApproachX"),
                        tag.getInt("BenchRestApproachY"), tag.getInt("BenchRestApproachZ"));
                if (level().hasChunkAt(approach)) {
                    setPos(approach.getX() + 0.5D, approach.getY(), approach.getZ() + 0.5D);
                } else {
                    setPos(getX(), getY() - 0.5D, getZ());
                }
            } else {
                setPos(getX(), getY() - 0.5D, getZ());
            }
        }
        cachedAppearance = null;
        cachedAppearanceSeed = Integer.MIN_VALUE;
        if (tag.contains("AppearanceSeed")) this.entityData.set(APPEARANCE_SEED, tag.getInt("AppearanceSeed"));
        if (tag.getInt("HeightProfileVersion") >= 1 && tag.contains("HeightScale")) {
            float savedHeightScale = tag.getFloat("HeightScale");
            if (!Float.isFinite(savedHeightScale)) savedHeightScale = NpcAgeGroup.heightScaleFromSeed(getAppearanceSeed());
            this.entityData.set(HEIGHT_SCALE, Mth.clamp(savedHeightScale, 0.82F, 1.14F));
        } else {
            // Migrate old residents once: their former 0.92–1.08 range made almost everyone look alike.
            this.entityData.set(HEIGHT_SCALE, NpcAgeGroup.heightScaleFromSeed(getAppearanceSeed()));
        }
        if (tag.contains("Gender")) this.entityData.set(GENDER, tag.getInt("Gender"));
        if (tag.contains("Personality")) this.entityData.set(PERSONALITY, tag.getByte("Personality"));
        this.ambientPopulation = tag.getBoolean("AmbientPopulation");
        // Smoking is an ephemeral idle animation; an NPC resumes its normal routine after reload.
        setSmoking(false);
        mainHandBeforeSmoking = ItemStack.EMPTY;
        // Reapply officer attributes as well as the synced role flag after world reload.
        setPoliceOfficer(tag.getBoolean("PoliceOfficer"));
        policeInvestigationCaseId = tag.getInt("PoliceInvestigationCaseId");
        if (isPoliceOfficer() && policeInvestigationCaseId > 0
                && tag.contains("PoliceInvestigationX") && tag.contains("PoliceInvestigationY")
                && tag.contains("PoliceInvestigationZ")) {
            policeInvestigationPosition = new BlockPos(tag.getInt("PoliceInvestigationX"),
                    tag.getInt("PoliceInvestigationY"), tag.getInt("PoliceInvestigationZ"));
            policeInvestigationUntilGameTime = tag.getLong("PoliceInvestigationUntil");
            policeInvestigationTicks = clamp(tag.getInt("PoliceInvestigationTicks"), 0, 100);
        } else {
            policeInvestigationPosition = null;
            policeInvestigationCaseId = 0;
            policeInvestigationUntilGameTime = Long.MIN_VALUE;
            policeInvestigationTicks = 0;
        }
        int savedKnockdown = tag.contains("KnockdownTicks")
                ? clamp(tag.getInt("KnockdownTicks"), 0, MAX_KNOCKDOWN_TICKS) : 0;
        this.entityData.set(KNOCKDOWN_TICKS, savedKnockdown);
        int savedSurrender = savedKnockdown > 0 ? 0 : (tag.contains("SurrenderTicks")
                ? clamp(tag.getInt("SurrenderTicks"), 0, MAX_SURRENDER_TICKS) : 0);
        this.entityData.set(SURRENDER_TICKS, savedSurrender);
        if (savedSurrender > 0 && tag.contains("SurrenderLookX")
                && tag.contains("SurrenderLookY") && tag.contains("SurrenderLookZ")) {
            double lookX = tag.getDouble("SurrenderLookX");
            double lookY = tag.getDouble("SurrenderLookY");
            double lookZ = tag.getDouble("SurrenderLookZ");
            if (Double.isFinite(lookX) && Double.isFinite(lookY) && Double.isFinite(lookZ)) {
                surrenderLookAtPosition = new Vec3(lookX, lookY, lookZ);
            } else {
                surrenderLookAtPosition = position().add(getLookAngle().scale(3.0D));
            }
        } else {
            surrenderLookAtPosition = position().add(getLookAngle().scale(3.0D));
        }
        if (savedKnockdown > 0) setPose(Pose.SWIMMING);
        else if (savedSurrender > 0) setPose(Pose.CROUCHING);
        int savedInjuryTicks = tag.contains("InjuryTicks")
                ? clamp(tag.getInt("InjuryTicks"), 0, MAX_INJURY_TICKS) : 0;
        float savedInjurySeverity = tag.contains("InjurySeverity")
                ? tag.getFloat("InjurySeverity") : 0.0F;
        if (!Float.isFinite(savedInjurySeverity)) savedInjurySeverity = 0.0F;
        this.entityData.set(INJURY_TICKS, savedInjuryTicks);
        this.entityData.set(INJURY_SEVERITY,
                savedInjuryTicks > 0 ? Mth.clamp(savedInjurySeverity, 0.0F, 1.0F) : 0.0F);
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
                memory.lastWitnessedCrimeGameTime = memoryTag.contains("LastWitnessedCrimeGameTime")
                        ? memoryTag.getLong("LastWitnessedCrimeGameTime") : Long.MIN_VALUE;
                memory.lastWitnessedCrimeType = memoryTag.getString("LastWitnessedCrimeType");
                memory.lastWitnessedCrimeWasRumor = memoryTag.getBoolean("LastWitnessedCrimeWasRumor");
                memory.lastMurderedNpcName = memoryTag.getString("LastMurderedNpcName");
                memory.lastMurderWitnessedGameTime = memoryTag.contains("LastMurderWitnessedGameTime")
                        ? memoryTag.getLong("LastMurderWitnessedGameTime") : Long.MIN_VALUE;
                memory.lastRumoredMurderNpcName = memoryTag.getString("LastRumoredMurderNpcName");
                memory.suspicion = memoryTag.contains("Suspicion")
                        ? clamp(memoryTag.getInt("Suspicion"), 0, 100) : 0;
                memory.lastSuspicionUpdateTick = memoryTag.contains("LastSuspicionUpdateTick")
                        ? memoryTag.getLong("LastSuspicionUpdateTick") : Long.MIN_VALUE;
                memory.lastSuspicionEventTick = memoryTag.contains("LastSuspicionEventTick")
                        ? memoryTag.getLong("LastSuspicionEventTick") : Long.MIN_VALUE;
                memory.lastIdentifiedTick = memoryTag.contains("LastIdentifiedTick")
                        ? memoryTag.getLong("LastIdentifiedTick") : Long.MIN_VALUE;
                memory.recognizedPlayer = memoryTag.getBoolean("RecognizedPlayer");
                String savedConversationTopic = memoryTag.getString("LastConversationTopic");
                String savedConversationContext = memoryTag.getString("LastConversationContext");
                if (isValidConversationContext(savedConversationTopic, savedConversationContext)) {
                    memory.lastConversationTopic = savedConversationTopic;
                    memory.lastConversationContext = savedConversationContext;
                    memory.lastConversationGameTime = memoryTag.contains("LastConversationGameTime")
                            ? memoryTag.getLong("LastConversationGameTime") : Long.MIN_VALUE;
                    memory.lastConversationFollowupGameTime =
                            memoryTag.contains("LastConversationFollowupGameTime")
                                    ? memoryTag.getLong("LastConversationFollowupGameTime") : Long.MIN_VALUE;
                }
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
                this.socialMemories.put(socialTag.getUUID("Npc"), memory);
                if (this.socialMemories.size() > MAX_SOCIAL_CONTACTS) {
                    Iterator<UUID> iterator = this.socialMemories.keySet().iterator();
                    iterator.next();
                    iterator.remove();
                }
            }
        }

        this.applyPersonalityAttributes();
        this.updateInjuryMovementModifier();
        this.refreshDimensions();
    }


    /**
     * Gives permanent residents occasional, visible downtime on the mod's city benches.
     * Searches only already-loaded blocks, approaches the open side of the seat, and uses
     * an entity pose rather than a passenger anchor so the resident remains independently saved.
     */
    private final class BenchRestGoal extends Goal {
        private BlockPos benchPosition;
        private BlockPos approachPosition;
        private Direction seatFacing;
        private boolean resting;
        private long travelDeadline;
        private long restDeadline;
        private long nextRepathTick;
        private int pathAttempts;

        private BenchRestGoal() {
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            long now = level().getGameTime();
            if (nextBenchSearchGameTime == Long.MIN_VALUE) {
                // Initial jitter prevents all nearby residents from scanning the same street grid after a reload.
                nextBenchSearchGameTime = now + 200L
                        + Math.floorMod(getUUID().getLeastSignificantBits(), 1_200L);
            }
            if (now < nextBenchSearchGameTime || ambientPopulation || isPoliceOfficer()
                    || isSociallyTalking() || isKnockedDown() || isSurrendering() || isRetaliating()
                    || getTarget() != null || followingPlayer != null || isSprinting()
                    || !onGround() || isInWaterOrBubble() || hurtTime > 0
                    || !getNavigation().isDone() || !isWithinDailyActivityWindow()
                    || getRoutine().destinationAt(level().getDayTime()) != NpcRoutine.Destination.MEETING
                    || witnessSprintUntilGameTime > now || deathShockUntilGameTime > now
                    || panicFleeUntilGameTime > now
                    || !level().getEntitiesOfClass(Monster.class,
                            getBoundingBox().inflate(8.0D), Monster::isAlive).isEmpty()) {
                return false;
            }

            // Spread expensive scans over several in-game minutes and keep bench visits uncommon.
            nextBenchSearchGameTime = now + 2_400L + random.nextInt(2_400);
            if (random.nextInt(3) != 0) {
                return false;
            }

            BenchCandidate candidate = findNearbyBenchCandidate();
            if (candidate == null) {
                return false;
            }
            benchPosition = candidate.bench();
            approachPosition = candidate.approach();
            seatFacing = candidate.facing();
            return true;
        }

        @Override
        public boolean canContinueToUse() {
            long now = level().getGameTime();
            if (benchPosition == null || approachPosition == null || seatFacing == null
                    || !isAlive() || isSociallyTalking() || isKnockedDown() || isSurrendering() || isRetaliating()
                    || getTarget() != null || followingPlayer != null || hurtTime > 0
                    || witnessSprintUntilGameTime > now || deathShockUntilGameTime > now
                    || panicFleeUntilGameTime > now
                    || !isWithinDailyActivityWindow() || !isBenchStillPresent()) {
                return false;
            }
            return resting ? now < restDeadline : now < travelDeadline;
        }

        @Override
        public void start() {
            long now = level().getGameTime();
            travelDeadline = now + 600L;
            nextRepathTick = now;
            pathAttempts = 0;
            resting = false;
            setSprinting(false);
            tryMoveToApproach();
        }

        private void tryMoveToApproach() {
            if (approachPosition == null) return;
            boolean started = getNavigation().moveTo(
                    approachPosition.getX() + 0.5D,
                    approachPosition.getY(),
                    approachPosition.getZ() + 0.5D,
                    0.78D);
            nextRepathTick = level().getGameTime() + 40L;
            if (!started) {
                pathAttempts++;
            }
        }

        @Override
        public void tick() {
            if (benchPosition == null || approachPosition == null || seatFacing == null) return;
            long now = level().getGameTime();

            if (!resting) {
                double approachX = approachPosition.getX() + 0.5D;
                double approachY = approachPosition.getY();
                double approachZ = approachPosition.getZ() + 0.5D;
                if (distanceToSqr(approachX, approachY, approachZ) <= 2.25D) {
                    beginBenchRest(now);
                    return;
                }

                if (getNavigation().isDone() && now >= nextRepathTick) {
                    if (pathAttempts >= 2 || now >= travelDeadline) {
                        benchPosition = null;
                        return;
                    }
                    tryMoveToApproach();
                }
                return;
            }

            // Keep the seat pose stable without mounting a disposable entity or changing save ownership.
            Vec3 seat = seatPosition(benchPosition, seatFacing);
            getNavigation().stop();
            setPos(seat.x, seat.y, seat.z);
            setDeltaMovement(Vec3.ZERO);
            setYRot(seatFacing.toYRot());
            setYBodyRot(seatFacing.toYRot());
            setYHeadRot(seatFacing.toYRot());
            getLookControl().setLookAt(seat.x + seatFacing.getStepX() * 3.0D,
                    seat.y + 1.25D, seat.z + seatFacing.getStepZ() * 3.0D, 10.0F, 10.0F);
        }

        private void beginBenchRest(long now) {
            if (!isBenchStillPresent() || !isBenchAvailable()) {
                benchPosition = null;
                return;
            }
            Vec3 seat = seatPosition(benchPosition, seatFacing);
            AABB targetBox = getBoundingBox().move(
                    seat.x - getX(), seat.y - getY(), seat.z - getZ());
            if (!level().noCollision(HumanNpcEntity.this, targetBox)) {
                benchPosition = null;
                return;
            }

            getNavigation().stop();
            setPos(seat.x, seat.y, seat.z);
            setDeltaMovement(Vec3.ZERO);
            setNoGravity(true);
            setBenchResting(true);
            benchRestPosition = benchPosition.immutable();
            benchRestApproachPosition = approachPosition.immutable();
            setYRot(seatFacing.toYRot());
            setYBodyRot(seatFacing.toYRot());
            setYHeadRot(seatFacing.toYRot());
            setSprinting(false);
            restDeadline = now + 180L + random.nextInt(240);
            resting = true;
        }

        private boolean isBenchStillPresent() {
            if (!level().hasChunkAt(benchPosition)) return false;
            BlockState state = level().getBlockState(benchPosition);
            return state.getBlock() instanceof CityPropBlock bench
                    && bench.isBenchBlock() && bench.getBenchFacing(state) != null;
        }

        private boolean isBenchAvailable() {
            AABB area = new AABB(benchPosition).inflate(0.35D, 1.15D, 0.35D);
            boolean occupiedByResident = !level().getEntitiesOfClass(
                    HumanNpcEntity.class, area,
                    other -> other != HumanNpcEntity.this && other.isAlive()
                            && other.isBenchRestingAt(benchPosition)).isEmpty();
            if (occupiedByResident) return false;

            AABB seatArea = new AABB(benchPosition).inflate(0.25D, 0.25D, 0.25D);
            return level().getEntitiesOfClass(BenchSeatEntity.class, seatArea,
                    seat -> !seat.getPassengers().isEmpty()).isEmpty();
        }

        @Override
        public void stop() {
            getNavigation().stop();
            boolean wasResting = resting || isBenchResting();
            if (wasResting) {
                setNoGravity(false);
                setBenchResting(false);
                if (approachPosition != null && level().hasChunkAt(approachPosition)) {
                    setPos(approachPosition.getX() + 0.5D,
                            approachPosition.getY(),
                            approachPosition.getZ() + 0.5D);
                }
                setDeltaMovement(Vec3.ZERO);
            }
            benchRestPosition = null;
            benchRestApproachPosition = null;
            benchPosition = null;
            approachPosition = null;
            seatFacing = null;
            resting = false;
        }
    }

    private BenchCandidate findNearbyBenchCandidate() {
        List<BenchCandidate> candidates = new ArrayList<>();
        int radius = BENCH_SEARCH_RADIUS;
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                for (int dy = -1; dy <= 1; dy++) {
                    cursor.set(getBlockX() + dx, getBlockY() + dy, getBlockZ() + dz);
                    if (!level().hasChunkAt(cursor)) continue;

                    BlockPos benchPosition = cursor.immutable();
                    BlockState state = level().getBlockState(benchPosition);
                    if (!(state.getBlock() instanceof CityPropBlock bench) || !bench.isBenchBlock()) {
                        continue;
                    }
                    double distanceSqr = distanceToSqr(
                            benchPosition.getX() + 0.5D,
                            benchPosition.getY() + 0.5D,
                            benchPosition.getZ() + 0.5D);
                    if (distanceSqr < 16.0D || distanceSqr > (double) radius * radius) continue;

                    Direction baseFacing = bench.getBenchFacing(state);
                    if (baseFacing == null) continue;
                    Direction[] possibleFacing = {
                            baseFacing, baseFacing.getOpposite(),
                            baseFacing.getClockWise(), baseFacing.getCounterClockWise()
                    };
                    for (Direction facing : possibleFacing) {
                        BlockPos approach = benchPosition.relative(facing);
                        if (!level().hasChunkAt(approach)
                                || !level().hasChunkAt(approach.below())
                                || !level().hasChunkAt(approach.above())) {
                            continue;
                        }
                        BlockState approachFloor = level().getBlockState(approach.below());
                        if (!approachFloor.isFaceSturdy(level(), approach.below(), Direction.UP)
                                || !level().getBlockState(approach).isAir()
                                || !level().getBlockState(approach.above()).isAir()) {
                            continue;
                        }

                        Vec3 seat = seatPosition(benchPosition, facing);
                        AABB seatBox = getBoundingBox().move(
                                seat.x - getX(), seat.y - getY(), seat.z - getZ());
                        if (!level().noCollision(this, seatBox)) continue;

                        AABB seatArea = new AABB(benchPosition).inflate(0.35D, 1.15D, 0.35D);
                        if (!level().getEntitiesOfClass(HumanNpcEntity.class, seatArea,
                                other -> other != this && other.isAlive()
                                        && other.isBenchRestingAt(benchPosition)).isEmpty()) {
                            continue;
                        }
                        AABB playerSeatArea = new AABB(benchPosition).inflate(0.25D, 0.25D, 0.25D);
                        if (!level().getEntitiesOfClass(BenchSeatEntity.class, playerSeatArea,
                                seatEntity -> !seatEntity.getPassengers().isEmpty()).isEmpty()) {
                            continue;
                        }

                        candidates.add(new BenchCandidate(benchPosition, approach, facing, distanceSqr));
                        break;
                    }
                }
            }
        }

        if (candidates.isEmpty()) return null;
        candidates.sort(Comparator.comparingDouble(BenchCandidate::distanceSqr));
        // Choosing among the three closest free benches prevents every resident selecting one seat.
        return candidates.get(random.nextInt(Math.min(3, candidates.size())));
    }

    private static Vec3 seatPosition(BlockPos bench, Direction facing) {
        return new Vec3(
                bench.getX() + 0.5D + facing.getStepX() * 0.20D,
                bench.getY() + 0.50D,
                bench.getZ() + 0.5D + facing.getStepZ() * 0.20D);
    }

    /**
     * A rare ambient idle pause. The entity actually holds a cigarette and exhales particles;
     * goal priority and continuation guards make danger, follow and daily travel take precedence.
     */
    private final class SmokingGoal extends Goal {
        private int remainingTicks;
        private long nextAttemptGameTime = Long.MIN_VALUE;

        private SmokingGoal() {
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            long now = level().getGameTime();
            if (now < nextAttemptGameTime || !isSmoker() || isSociallyTalking() || isKnockedDown()
                    || isRetaliating() || getTarget() != null || followingPlayer != null
                    || isSprinting() || !onGround() || isInWaterOrBubble()
                    || hurtTime > 0 || !getNavigation().isDone()) {
                return false;
            }
            nextAttemptGameTime = now + 600L + random.nextInt(1_200);
            return random.nextInt(2) == 0;
        }

        @Override
        public boolean canContinueToUse() {
            return remainingTicks > 0 && isAlive() && isSmoker() && !isSociallyTalking() && !isKnockedDown()
                    && !isRetaliating() && getTarget() == null && followingPlayer == null
                    && !isSprinting() && !isInWaterOrBubble() && hurtTime <= 0;
        }

        @Override
        public void start() {
            remainingTicks = 120 + random.nextInt(120);
            mainHandBeforeSmoking = getItemBySlot(EquipmentSlot.MAINHAND).copy();
            setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Huhumn.CIGARETTE.get()));
            setSmoking(true);
            getNavigation().stop();
            setSprinting(false);
        }

        @Override
        public void tick() {
            remainingTicks--;
            if (remainingTicks % 16 == 0 && level() instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE,
                        getX(), getY() + 1.48D, getZ(),
                        1, 0.018D, 0.018D, 0.018D, 0.002D);
            }
            getLookControl().setLookAt(getX() + getLookAngle().x * 2.0D,
                    getEyeY(), getZ() + getLookAngle().z * 2.0D, 8.0F, 12.0F);
        }

        @Override
        public void stop() {
            setSmoking(false);
            if (getItemBySlot(EquipmentSlot.MAINHAND).is(Huhumn.CIGARETTE.get())) {
                setItemSlot(EquipmentSlot.MAINHAND, mainHandBeforeSmoking);
            }
            mainHandBeforeSmoking = ItemStack.EMPTY;
            remainingTicks = 0;
        }
    }

    /**
     * Sends persistent civilians to nearby vanilla points of interest according to their
     * individual schedule: beds at rest time, job-site blocks during work hours and bells
     * during social hours. It is intentionally lower priority than danger and social reactions.
     */
    private final class DailyDestinationGoal extends Goal {
        private BlockPos destination;
        private NpcRoutine.Destination scheduledDestination;
        private long arrivalDeadline;
        private int repathDelay;
        private int failedPathAttempts;

        private DailyDestinationGoal() {
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            long now = level().getGameTime();
            if (now < nextRoutineDestinationSearchTick
                    || ambientPopulation || isPoliceOfficer() || isSociallyTalking() || isKnockedDown()
                    || isRetaliating() || getTarget() != null || followingPlayer != null
                    || witnessSprintUntilGameTime > now
                    || deathShockUntilGameTime > now || panicFleeUntilGameTime > now
                    || !getNavigation().isDone()) {
                return false;
            }

            scheduledDestination = getRoutine().destinationAt(level().getDayTime());
            destination = findRoutineDestination(scheduledDestination);
            nextRoutineDestinationSearchTick = now + 400L + random.nextInt(200);
            if (destination == null) {
                return false;
            }

            if (distanceToSqr(destination.getX() + 0.5D, destination.getY(),
                    destination.getZ() + 0.5D) <= 64.0D) {
                rememberRoutinePoiVisit(destination);
                destination = null;
                return false;
            }
            return true;
        }

        @Override
        public boolean canContinueToUse() {
            long now = level().getGameTime();
            return destination != null && now < arrivalDeadline
                    && !isSociallyTalking() && !isKnockedDown() && !isRetaliating() && getTarget() == null
                    && followingPlayer == null && witnessSprintUntilGameTime <= now
                    && deathShockUntilGameTime <= now && panicFleeUntilGameTime <= now
                    && getRoutine().destinationAt(level().getDayTime()) == scheduledDestination
                    && distanceToSqr(destination.getX() + 0.5D, destination.getY(),
                    destination.getZ() + 0.5D) > 16.0D;
        }

        @Override
        public void start() {
            arrivalDeadline = level().getGameTime() + 2_400L;
            repathDelay = 0;
            failedPathAttempts = 0;
            setSprinting(false);
            tryMoveToDestination();
        }

        private void tryMoveToDestination() {
            if (destination == null) return;
            boolean started = getNavigation().moveTo(
                    destination.getX() + 0.5D, destination.getY(),
                    destination.getZ() + 0.5D, 0.82D);
            if (started) {
                repathDelay = 20;
                return;
            }

            failedPathAttempts++;
            if (failedPathAttempts >= 2) {
                destination = null;
                nextRoutineDestinationSearchTick = level().getGameTime() + 800L;
                getNavigation().stop();
            } else {
                repathDelay = 40;
            }
        }

        @Override
        public void tick() {
            if (destination == null) return;
            getLookControl().setLookAt(destination.getX() + 0.5D,
                    destination.getY() + 0.8D, destination.getZ() + 0.5D, 20.0F, 20.0F);

            if (distanceToSqr(destination.getX() + 0.5D, destination.getY(),
                    destination.getZ() + 0.5D) <= 16.0D) {
                rememberRoutinePoiVisit(destination);
                destination = null;
                getNavigation().stop();
                return;
            }

            if (repathDelay > 0) {
                repathDelay--;
            } else if (!getNavigation().isInProgress()) {
                tryMoveToDestination();
            }
        }

        @Override
        public void stop() {
            if (destination != null
                    && distanceToSqr(destination.getX() + 0.5D, destination.getY(),
                    destination.getZ() + 0.5D) <= 16.0D) {
                rememberRoutinePoiVisit(destination);
            }
            destination = null;
            scheduledDestination = null;
            getNavigation().stop();
            if (!isRetaliating() && witnessSprintUntilGameTime <= level().getGameTime()) {
                setSprinting(false);
            }
        }
    }

    /**
     * Occasionally approaches a remembered civilian during its active hours.
     * This turns acquaintance memory into visible group behaviour without constant path recalculation.
     */
    private final class ApproachAcquaintanceGoal extends Goal {
        private HumanNpcEntity target;
        private long nextSearchTick;

        private ApproachAcquaintanceGoal() {
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            long now = level().getGameTime();
            if (now < nextSearchTick || (lastSocialApproachTick != Long.MIN_VALUE
                    && now - lastSocialApproachTick < 600L)
                    || !isWithinDailyActivityWindow() || isPoliceOfficer() || ambientPopulation
                    || isSociallyTalking() || isKnockedDown() || isSurrendering()
                    || isRetaliating() || getTarget() != null || followingPlayer != null
                    || isSprinting() || isSmoking() || isBenchResting() || hurtTime > 0
                    || !onGround() || isInWaterOrBubble() || getNavigation().isInProgress()) {
                return false;
            }

            nextSearchTick = now + 40L + random.nextInt(40);
            if (random.nextDouble() >= getPersonality().conversationChance()) {
                return false;
            }
            HumanNpcEntity candidate = null;
            double nearestDistance = Double.MAX_VALUE;
            java.util.List<HumanNpcEntity> nearby = level().getEntitiesOfClass(
                    HumanNpcEntity.class,
                    getBoundingBox().inflate(10.0D),
                    other -> other != HumanNpcEntity.this && other.isAlive()
                            && !other.isRemoved() && !other.isAmbientPopulation()
                            && !other.isPoliceOfficer() && !other.isSociallyTalking()
                            && !other.isKnockedDown() && !other.isSurrendering()
                            && !other.isRetaliating() && other.getTarget() == null
                            && other.followingPlayer == null && !other.isSprinting()
                            && !other.isSmoking() && !other.isBenchResting()
                            && other.hurtTime <= 0 && other.onGround()
                            && !other.isInWaterOrBubble() && !other.getNavigation().isInProgress()
                            && getUUID().compareTo(other.getUUID()) < 0
            );

            for (HumanNpcEntity other : nearby) {
                SocialMemory memory = socialMemories.get(other.getUUID());
                if (memory == null || memory.familiarity < 25 || !hasLineOfSight(other)
                        || random.nextDouble() >= other.getPersonality().conversationChance()) {
                    continue;
                }
                double distance = distanceToSqr(other);
                if (distance < 9.0D || distance > 100.0D || distance >= nearestDistance) {
                    continue;
                }
                candidate = other;
                nearestDistance = distance;
            }
            this.target = candidate;
            return this.target != null;
        }

        @Override
        public boolean canContinueToUse() {
            if (target == null || !target.isAlive() || target.isRemoved()
                    || !isWithinDailyActivityWindow() || isRetaliating() || getTarget() != null
                    || followingPlayer != null || isKnockedDown() || isSurrendering()
                    || hurtTime > 0 || witnessSprintUntilGameTime > level().getGameTime()) {
                return false;
            }

            if (isSociallyTalking()) {
                return socialConversationPartner == target && target.socialConversationPartner == HumanNpcEntity.this
                        && target.isSociallyTalking()
                        && level().getGameTime() < socialConversationUntilGameTime
                        && distanceToSqr(target) <= 25.0D;
            }

            if (target.isSociallyTalking() || target.isRetaliating() || target.getTarget() != null
                    || target.isKnockedDown() || target.isSurrendering() || target.followingPlayer != null
                    || target.isSprinting() || target.isSmoking() || target.isBenchResting()
                    || target.hurtTime > 0 || !target.onGround() || target.isInWaterOrBubble()) {
                return false;
            }

            double distance = distanceToSqr(target);
            return distance <= 6.25D
                    || (distance < 196.0D && !getNavigation().isDone());
        }

        @Override
        public void start() {
            if (target != null) {
                lastSocialApproachTick = level().getGameTime();
                getNavigation().moveTo(target, 0.72D);
            }
        }

        @Override
        public void tick() {
            if (target == null) {
                return;
            }

            if (isSociallyTalking()) {
                getNavigation().stop();
                getLookControl().setLookAt(target, 28.0F, 28.0F);
                return;
            }

            if (distanceToSqr(target) <= 6.25D && hasLineOfSight(target)) {
                beginSocialConversation(target);
                return;
            }

            if (!getNavigation().isInProgress()) {
                getNavigation().moveTo(target, 0.72D);
            }
        }

        @Override
        public void stop() {
            getNavigation().stop();
            if (isSociallyTalking()) {
                endSocialConversation();
            }
            target = null;
        }
    }

    /**
     * Holds movement and combat while the civilian is visibly down. The vanilla swimming pose
     * supplies the low player-like silhouette and reduced hitbox until recovery.
     */
    private final class SurrenderGoal extends Goal {
        private SurrenderGoal() {
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            return isSurrendering() && !isKnockedDown() && isAlive();
        }

        @Override
        public boolean canContinueToUse() {
            return canUse();
        }

        @Override
        public void start() {
            getNavigation().stop();
            setTarget(null);
            setSprinting(false);
        }

        @Override
        public void tick() {
            getNavigation().stop();
            setSprinting(false);
            getLookControl().setLookAt(surrenderLookAtPosition.x,
                    surrenderLookAtPosition.y, surrenderLookAtPosition.z, 12.0F, 12.0F);
        }

        @Override
        public void stop() {
            getNavigation().stop();
            if (!isKnockedDown() && !isSurrendering() && getPose() == Pose.CROUCHING) {
                setPose(isInWaterOrBubble() ? Pose.SWIMMING : Pose.STANDING);
            }
        }
    }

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
    /** Finds nearby bodies. Rare reflective-vest residents perform a short cleanup task. */
    private final class CorpseDiscoveryGoal extends Goal {
        private HumanCorpseEntity target;
        private int repathDelay;
        private int cleanupTicks;
        private CorpseDiscoveryGoal() { setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK)); }

        @Override public boolean canUse() {
            if (isCorpse() || isPoliceOfficer() || isKnockedDown() || isSurrendering()
                    || isRetaliating() || getTarget() != null
                    || level().getGameTime() < nextCorpseScanGameTime) return false;
            nextCorpseScanGameTime = level().getGameTime() + 40L + random.nextInt(41);
            java.util.List<HumanCorpseEntity> bodies = level().getEntitiesOfClass(
                    HumanCorpseEntity.class, getBoundingBox().inflate(14.0D),
                    body -> body.isAlive() && body.distanceToSqr(HumanNpcEntity.this) <= 196.0D
                            && hasLineOfSight(body)
                            && (isSanitationWorker() || !body.hasBeenDiscoveredBy(getUUID())));
            target = bodies.stream()
                    .min(Comparator.comparingDouble(body -> HumanNpcEntity.this.distanceToSqr(body)))
                    .orElse(null);
            if (target != null && isSanitationWorker()
                    && !target.tryClaimCleanup(getUUID(), level().getGameTime())) target = null;
            return target != null;
        }
        @Override public boolean canContinueToUse() {
            return target != null && target.isAlive() && !isRetaliating() && getTarget() == null
                    && !isKnockedDown() && !isSurrendering() && distanceToSqr(target) <= 256.0D
                    && (isSanitationWorker()
                        ? target.tryClaimCleanup(getUUID(), level().getGameTime())
                        : !target.hasBeenDiscoveredBy(getUUID()));
        }
        @Override public void start() { repathDelay = 0; cleanupTicks = 0; }
        @Override public void tick() {
            if (target == null || !target.isAlive()) return;
            getLookControl().setLookAt(target, 20.0F, 20.0F);
            if (distanceToSqr(target) > 9.0D) {
                if (repathDelay-- <= 0 || !getNavigation().isInProgress()) {
                    getNavigation().moveTo(target, isSanitationWorker() ? 0.82D : 0.92D);
                    repathDelay = 10;
                }
                return;
            }
            getNavigation().stop();
            if (!isSanitationWorker()) {
                target.markDiscoveredBy(getUUID());
                witnessCorpseFound(target);
                target = null;
                return;
            }
            if (!target.tryClaimCleanup(getUUID(), level().getGameTime())) { target = null; return; }
            cleanupTicks++;
            if (cleanupTicks >= 100) {
                net.minecraft.core.BlockPos bodyPos = target.blockPosition();
                target.discard();
                if (level() instanceof ServerLevel serverLevel) {
                    serverLevel.sendParticles(ParticleTypes.CLOUD,
                            bodyPos.getX() + 0.5D, bodyPos.getY() + 0.25D, bodyPos.getZ() + 0.5D,
                            12, 0.32D, 0.12D, 0.32D, 0.015D);
                    Component notice = Component.translatable("event.huhumn.body_removed", getNpcName());
                    for (Player nearby : serverLevel.players()) {
                        if (nearby.distanceToSqr(Vec3.atCenterOf(bodyPos)) <= 24.0D * 24.0D) nearby.sendSystemMessage(notice);
                    }
                }
                target = null;
            }
        }
        @Override public void stop() {
            getNavigation().stop();
            if (target != null && isSanitationWorker()) target.releaseCleanupClaim(getUUID());
            target = null;
            cleanupTicks = 0;
        }
    }

    /** Travels to a reported scene, searches it, then records the officer's findings. */
    private final class PoliceInvestigationGoal extends Goal {
        private PoliceInvestigationGoal() { setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK)); }
        @Override public boolean canUse() {
            return isPoliceOfficer() && policeInvestigationCaseId > 0
                    && policeInvestigationPosition != null
                    && level().getGameTime() < policeInvestigationUntilGameTime
                    && !isKnockedDown() && !isSurrendering() && getTarget() == null;
        }
        @Override public boolean canContinueToUse() { return canUse(); }
        @Override public void start() { policeInvestigationRepathDelay = 0; setSprinting(false); }
        @Override public void tick() {
            if (policeInvestigationPosition == null) return;
            BlockPos scene = policeInvestigationPosition;
            double targetX = scene.getX() + 0.5D;
            double targetY = scene.getY();
            double targetZ = scene.getZ() + 0.5D;
            getLookControl().setLookAt(targetX, targetY + 0.6D, targetZ, 20.0F, 20.0F);
            if (distanceToSqr(targetX, targetY, targetZ) > 16.0D) {
                if (policeInvestigationRepathDelay-- <= 0 || !getNavigation().isInProgress()) {
                    getNavigation().moveTo(targetX, targetY, targetZ, 0.95D);
                    policeInvestigationRepathDelay = 12;
                }
                return;
            }
            getNavigation().stop();
            policeInvestigationTicks++;
            if (policeInvestigationTicks % 30 == 0 && level() instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(ParticleTypes.ENCHANT,
                        targetX, targetY + 0.15D, targetZ, 3, 0.35D, 0.12D, 0.35D, 0.02D);
            }
            if (policeInvestigationTicks >= 100 && level() instanceof ServerLevel serverLevel) {
                PoliceManager.completeSceneInvestigation(serverLevel,
                        policeInvestigationCaseId, HumanNpcEntity.this);
            }
        }
        @Override public void stop() {
            getNavigation().stop();
            // Interruptions by combat leave the assignment intact; it resumes afterwards.
        }
    }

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
        private long lastWitnessedCrimeGameTime = Long.MIN_VALUE;
        private String lastWitnessedCrimeType = "";
        private boolean lastWitnessedCrimeWasRumor;
        private String lastMurderedNpcName = "";
        private long lastMurderWitnessedGameTime = Long.MIN_VALUE;
        private String lastRumoredMurderNpcName = "";
        private int suspicion;
        private long lastSuspicionUpdateTick = Long.MIN_VALUE;
        private long lastSuspicionEventTick = Long.MIN_VALUE;
        private long lastIdentifiedTick = Long.MIN_VALUE;
        private boolean recognizedPlayer;
        private String lastConversationTopic = "";
        private String lastConversationContext = "";
        private long lastConversationGameTime = Long.MIN_VALUE;
        private long lastConversationFollowupGameTime = Long.MIN_VALUE;
    }
}
