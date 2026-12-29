package ru.huhumn.career;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.PacketDistributor;
import ru.huhumn.Huhumn;
import ru.huhumn.network.ContractBoardDataPacket;
import ru.huhumn.entity.HumanNpcEntity;
import ru.huhumn.entity.NpcAppearance;
import ru.huhumn.entity.NpcOccupation;
import ru.huhumn.entity.NpcPersonality;
import ru.huhumn.entity.NpcRoutine;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

/**
 * Server-authoritative player career and contract state.
 * Offers are built from persistent, hand-placed NPCs; temporary ambient pedestrians
 * are deliberately excluded so an accepted contract cannot disappear with a crowd cleanup.
 */
@Mod.EventBusSubscriber(modid = Huhumn.MOD_ID)
public final class CareerManager {
    private static final String ROOT_KEY = "HuhumnCareer";
    private static final String ACTIVE_TARGET = "ActiveTarget";
    private static final String LEGACY_ACTIVE_DIMENSION = "ActiveDimension";
    private static final String ACTIVE_REWARD = "ActiveReward";
    private static final String ACTIVE_NAME = "ActiveName";
    private static final String ACTIVE_ROUTINE = "ActiveRoutine";
    public static final int ROUTINE_CONTRACT_BONUS = 40;
    private static final double BOARD_RADIUS = 96.0D;
    private static final int MAX_OFFERS = 4;
    private static final int MAX_NAME_LENGTH = 64;
    public static final int STAKEOUT_REQUIRED_TICKS = 100;
    public static final int STAKEOUT_REWARD_CREDITS = 35;
    public static final int STAKEOUT_REWARD_XP = 10;
    public static final int EXTRACTION_RADIUS_BLOCKS = 64;
    public static final int EXTRACTION_TIME_LIMIT_TICKS = 2_400;
    public static final int EXTRACTION_REWARD_CREDITS = 35;
    public static final int EXTRACTION_REWARD_XP = 15;
    public static final int CLEAN_STREAK_MILESTONE = 3;
    public static final int CLEAN_STREAK_REWARD_CREDITS = 75;
    public static final int CLEAN_STREAK_REWARD_XP = 25;

    private static final int COMPLICATION_STANDARD = 0;
    private static final int COMPLICATION_CROWDED = 1;
    private static final int COMPLICATION_WATCHFUL = 2;
    private static final int COMPLICATION_PATROL = 3;

    private CareerManager() {}

    public record Offer(UUID id, String name, int personality, int distance, int reward,
                        boolean female, int bodyType, int hairStyle, int outfitVariant,
                        int headwearVariant, int appearanceSeed, int tier, int challenge,
                        int activityCount, int complication) {
        public NpcRoutine routine() {
            return NpcRoutine.fromAppearance(bodyType, hairStyle, outfitVariant, personality, female);
        }

        public ru.huhumn.entity.NpcOccupation occupation() {
            return ru.huhumn.entity.NpcOccupation.fromOutfitVariant(outfitVariant);
        }
    }
    public record Board(List<Offer> offers, UUID activeTarget, String activeName,
                        int experience, int credits, int completed, int ghost,
                        int clean, int exposed, int failed, int abandoned,
                        int stakeoutTicks, boolean stakeoutComplete,
                        boolean extractionActive, int extractionTicksRemaining,
                        int currentStreak, int activeTier, int activeChallenge,
                        int activeActivityCount, int activeComplication) {}

    public static Board createBoard(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        CompoundTag data = getData(player);
        UUID activeTarget = data.hasUUID(ACTIVE_TARGET) ? data.getUUID(ACTIVE_TARGET) : null;

        List<HumanNpcEntity> candidates = level.getEntitiesOfClass(
                HumanNpcEntity.class,
                player.getBoundingBox().inflate(BOARD_RADIUS),
                npc -> isContractTarget(npc)
                        && (activeTarget == null || !activeTarget.equals(npc.getUUID()))
                        && npc.distanceToSqr(player) <= BOARD_RADIUS * BOARD_RADIUS
        );
        candidates.sort(Comparator.comparingDouble(player::distanceToSqr));

        List<Offer> offers = new ArrayList<>();
        for (HumanNpcEntity npc : candidates) {
            if (offers.size() >= MAX_OFFERS) break;
            offers.add(createOffer(player, npc));
        }

        boolean extractionActive = data.getBoolean("ExtractionActive");
        long extractionRemaining = extractionActive
                ? data.getLong("ExtractionDeadline") - level.getGameTime() : 0L;
        int extractionTicksRemaining = (int) Math.max(0L,
                Math.min(EXTRACTION_TIME_LIMIT_TICKS, extractionRemaining));
        int activeTier = activeTarget == null ? 0
                : clampTier(data.contains("ActiveTier") ? data.getInt("ActiveTier") : 0);
        // Old saves may contain an active contract created before optional objectives existed.
        int activeChallenge = activeTarget == null ? 3
                : data.contains("ActiveChallenge") ? clampChallenge(data.getInt("ActiveChallenge")) : 3;
        return new Board(List.copyOf(offers), activeTarget, safeName(data.getString(ACTIVE_NAME)),
                nonNegative(data, "Experience"), nonNegative(data, "Credits"),
                nonNegative(data, "Completed"), nonNegative(data, "Ghost"),
                nonNegative(data, "Clean"), nonNegative(data, "Exposed"),
                nonNegative(data, "Failed"), nonNegative(data, "Abandoned"),
                Math.min(STAKEOUT_REQUIRED_TICKS, nonNegative(data, "StakeoutTicks")),
                data.getBoolean("StakeoutComplete"), extractionActive, extractionTicksRemaining,
                nonNegative(data, "CurrentStreak"), activeTier, activeChallenge,
                activeTarget == null ? 0 : clampActivityCount(data.getInt("ActiveActivityCount")),
                activeTarget == null ? COMPLICATION_STANDARD : clampComplication(
                        data.contains("ActiveComplication") ? data.getInt("ActiveComplication") : COMPLICATION_STANDARD));
    }

    private static boolean isContractTarget(HumanNpcEntity npc) {
        return npc != null && npc.isAlive() && !npc.isPoliceOfficer() && !npc.isAmbientPopulation();
    }

    private static Offer createOffer(ServerPlayer player, HumanNpcEntity npc) {
        int distance = Math.max(1, Math.round(player.distanceTo(npc)));
        int variation = Math.floorMod(npc.getUUID().hashCode() ^ player.getUUID().hashCode(), 56);
        int personalityBonus = npc.getPersonality() == NpcPersonality.BOLD ? 25 : 0;
        int baseReward = 100 + Math.round(distance * 1.25F) + variation + personalityBonus;
        int rank = CareerProgression.rankIndex(getExperience(player));
        int highestUnlockedTier = Math.min(3, rank / 2);
        int tierSeed = npc.getUUID().hashCode() ^ Integer.rotateLeft(player.getUUID().hashCode(), 7);
        int tier = Math.floorMod(tierSeed, highestUnlockedTier + 1);
        int challenge = Math.floorMod(npc.getUUID().hashCode() * 31 + player.getUUID().hashCode(), 3);
        int reward = Math.max(1, baseReward * tierRewardPercent(tier) / 100);
        NpcAppearance appearance = NpcAppearance.fromSeed(npc.getAppearanceSeed());
        int activityCount = countNearbyResidents(npc);
        int complication = selectComplication(npc, appearance.outfitVariant(), activityCount, tier, tierSeed);
        return new Offer(npc.getUUID(), safeName(npc.getNpcName()),
                npc.getPersonality().ordinal(), distance, reward, npc.isFemale(),
                appearance.bodyType().ordinal(), appearance.hairStyle(), appearance.outfitVariant(),
                appearance.headwearVariant(), npc.getAppearanceSeed(), tier, challenge, activityCount, complication);
    }

    /**
     * Samples only the target's loaded local surroundings. The query is bounded to 24 blocks,
     * counts temporary pedestrians as street activity, and never force-loads chunks.
     */
    private static int countNearbyResidents(HumanNpcEntity target) {
        List<HumanNpcEntity> nearby = target.level().getEntitiesOfClass(
                HumanNpcEntity.class,
                target.getBoundingBox().inflate(24.0D),
                resident -> resident != target && resident.isAlive() && !resident.isPoliceOfficer()
                        && resident.distanceToSqr(target) <= 576.0D
        );
        return Math.min(12, nearby.size());
    }

    private static int selectComplication(HumanNpcEntity target, int outfitVariant,
                                          int activityCount, int tier, int seed) {
        if (NpcOccupation.fromOutfitVariant(outfitVariant) == NpcOccupation.SECURITY_GUARD) {
            return COMPLICATION_PATROL;
        }
        if (activityCount >= 6) return COMPLICATION_CROWDED;
        if (target.getPersonality() == NpcPersonality.BOLD
                || target.getPersonality() == NpcPersonality.CURIOUS) {
            return COMPLICATION_WATCHFUL;
        }
        if (tier >= 2 && Math.floorMod(seed, 4) == 0) return COMPLICATION_PATROL;
        return COMPLICATION_STANDARD;
    }

    public static boolean accept(ServerPlayer player, UUID targetId) {
        CompoundTag data = getData(player);
        if (data.hasUUID(ACTIVE_TARGET)) {
            player.sendSystemMessage(Component.translatable("career.huhumn.already_active"));
            return false;
        }

        // Accept only an offer that this player could currently see on the server-generated board.
        Offer postedOffer = createBoard(player).offers().stream()
                .filter(offer -> offer.id().equals(targetId))
                .findFirst().orElse(null);
        if (postedOffer == null
                || !(player.serverLevel().getEntity(targetId) instanceof HumanNpcEntity target)
                || !isContractTarget(target)
                || player.distanceToSqr(target) > BOARD_RADIUS * BOARD_RADIUS) {
            player.sendSystemMessage(Component.translatable("career.huhumn.target_unavailable"));
            return false;
        }

        data.putUUID(ACTIVE_TARGET, target.getUUID());
        data.remove(LEGACY_ACTIVE_DIMENSION);
        data.putInt(ACTIVE_REWARD, postedOffer.reward());
        data.putInt("ActiveTier", postedOffer.tier());
        data.putInt("ActiveChallenge", postedOffer.challenge());
        data.putInt("ActiveActivityCount", postedOffer.activityCount());
        data.putInt("ActiveComplication", postedOffer.complication());
        data.putString(ACTIVE_NAME, safeName(target.getNpcName()));
        data.putInt(ACTIVE_ROUTINE, target.getRoutine().ordinal());
        data.putInt("StakeoutTicks", 0);
        data.putBoolean("StakeoutComplete", false);
        data.putLong("AcceptedAt", player.serverLevel().getGameTime());
        data.putBoolean("ExtractionActive", false);
        player.sendSystemMessage(Component.translatable(
                "career.huhumn.accepted", safeName(target.getNpcName()), postedOffer.reward()));
        return true;
    }

    /** Abandons the active contract without pretending it was completed or failed. */
    public static boolean cancel(ServerPlayer player) {
        CompoundTag data = getData(player);
        if (!data.hasUUID(ACTIVE_TARGET)) {
            player.sendSystemMessage(Component.translatable("career.huhumn.no_active"));
            return false;
        }

        increment(data, "Abandoned");
        data.putInt("CurrentStreak", 0);
        String targetName = safeName(data.getString(ACTIVE_NAME));
        clearActive(data);
        player.sendSystemMessage(Component.translatable("career.huhumn.abandoned", targetName));
        return true;
    }

    /**
     * Observe an accepted contract target through a spyglass while crouching. The progress is
     * cumulative and persisted on the player, so short interruptions and world reloads do not
     * discard the preparation already completed.
     */
    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)
                || player.level().isClientSide) {
            return;
        }
        tickExtraction(player);
        tickStakeout(player);
    }

    private static void tickExtraction(ServerPlayer player) {
        CompoundTag root = player.getPersistentData();
        if (!root.contains(ROOT_KEY, Tag.TAG_COMPOUND)) return;
        CompoundTag data = root.getCompound(ROOT_KEY);
        if (!data.getBoolean("ExtractionActive")) return;

        ServerLevel level = player.serverLevel();
        long now = level.getGameTime();
        if (!player.isAlive()
                || !data.hasUUID(ACTIVE_TARGET)
                || !level.dimension().location().toString().equals(data.getString("ExtractionDimension"))) {
            failExtraction(player, data);
            return;
        }
        if (now >= data.getLong("ExtractionDeadline")) {
            failExtraction(player, data);
            return;
        }

        double dx = player.getX() - data.getDouble("ExtractionX");
        double dy = player.getY() - data.getDouble("ExtractionY");
        double dz = player.getZ() - data.getDouble("ExtractionZ");
        double radiusSquared = (double) EXTRACTION_RADIUS_BLOCKS * EXTRACTION_RADIUS_BLOCKS;
        if (dx * dx + dy * dy + dz * dz >= radiusSquared && !hasNearbyPolice(player, data)) {
            completeExtraction(player, data);
        } else if (now % 20L == 0L) {
            syncBoard(player);
        }
    }

    private static boolean hasNearbyPolice(ServerPlayer player, CompoundTag data) {
        int clearance = clampComplication(data.getInt("ActiveComplication")) == COMPLICATION_PATROL
                ? 36 : 24;
        return !player.serverLevel().getEntitiesOfClass(HumanNpcEntity.class,
                player.getBoundingBox().inflate(clearance, 12.0D, clearance),
                npc -> npc.isAlive() && npc.isPoliceOfficer()
                        && npc.distanceToSqr(player) <= (double) clearance * clearance).isEmpty();
    }

    private static void failExtraction(ServerPlayer player, CompoundTag data) {
        String targetName = safeName(data.getString(ACTIVE_NAME));
        increment(data, "Failed");
        data.putInt("CurrentStreak", 0);
        clearActive(data);
        player.sendSystemMessage(Component.translatable("career.huhumn.extraction_failed", targetName));
        syncBoard(player);
    }

    private static void completeExtraction(ServerPlayer player, CompoundTag data) {
        String grade = data.getString("PendingGrade");
        if (!"ghost".equals(grade) && !"clean".equals(grade) && !"exposed".equals(grade)) {
            failExtraction(player, data);
            return;
        }
        String targetName = safeName(data.getString(ACTIVE_NAME));
        int reward = Math.min(100_000,
                nonNegative(data, "PendingReward") + EXTRACTION_REWARD_CREDITS);
        int xp = Math.min(100_000,
                nonNegative(data, "PendingXp") + EXTRACTION_REWARD_XP);
        boolean routineBonusEarned = data.getBoolean("PendingRoutineBonus");
        boolean stakeoutBonusEarned = data.getBoolean("PendingStakeoutBonus");
        boolean challengeActive = data.getBoolean("PendingChallengeActive");
        boolean challengeComplete = data.getBoolean("PendingChallengeComplete");
        int challengeCredits = nonNegative(data, "PendingChallengeCredits");
        int challengeXp = nonNegative(data, "PendingChallengeXp");

        int streakReward = 0;
        int streakXp = 0;
        int streak = nonNegative(data, "CurrentStreak");
        if ("ghost".equals(grade) || "clean".equals(grade)) {
            streak = Math.min(999, streak + 1);
            if (streak % CLEAN_STREAK_MILESTONE == 0) {
                streakReward = CLEAN_STREAK_REWARD_CREDITS;
                streakXp = CLEAN_STREAK_REWARD_XP;
                reward = Math.min(100_000, reward + streakReward);
                xp = Math.min(100_000, xp + streakXp);
            }
        } else {
            streak = 0;
        }
        data.putInt("CurrentStreak", streak);
        data.putInt("BestStreak", Math.max(nonNegative(data, "BestStreak"), streak));

        int careerBonusPercent = CareerProgression.contractBonusPercent(nonNegative(data, "Experience"));
        int careerBonus = (int) Math.floor(reward * careerBonusPercent / 100.0D);
        reward = Math.min(100_000, reward + careerBonus);

        int oldRank = CareerProgression.rankIndex(nonNegative(data, "Experience"));
        increment(data, "Completed");
        increment(data, grade.equals("ghost") ? "Ghost" : grade.equals("clean") ? "Clean" : "Exposed");
        add(data, "Credits", reward);
        add(data, "Experience", xp);
        int newExperience = nonNegative(data, "Experience");
        int newRank = CareerProgression.rankIndex(newExperience);
        clearActive(data);

        player.sendSystemMessage(Component.translatable(
                "career.huhumn.completed." + grade, targetName, reward, xp));
        player.sendSystemMessage(Component.translatable("career.huhumn.extraction_bonus",
                EXTRACTION_REWARD_CREDITS, EXTRACTION_REWARD_XP));
        if (routineBonusEarned) {
            player.sendSystemMessage(Component.translatable(
                    "career.huhumn.routine_bonus", ROUTINE_CONTRACT_BONUS));
        }
        if (stakeoutBonusEarned) {
            player.sendSystemMessage(Component.translatable(
                    "career.huhumn.stakeout.reward", STAKEOUT_REWARD_CREDITS, STAKEOUT_REWARD_XP));
        }
        if (careerBonus > 0) {
            player.sendSystemMessage(Component.translatable("career.huhumn.perk_reward", careerBonus));
        }
        if (streakReward > 0) {
            player.sendSystemMessage(Component.translatable(
                    "career.huhumn.streak_bonus", streak, streakReward, streakXp));
        }
        if (newRank > oldRank) {
            player.sendSystemMessage(Component.translatable("career.huhumn.rank_up",
                    Component.translatable(CareerProgression.rankTranslationKey(newExperience))));
        }
        if (challengeActive) {
            if (challengeComplete) {
                player.sendSystemMessage(Component.translatable("career.huhumn.challenge.completed",
                        challengeCredits, challengeXp));
            } else {
                player.sendSystemMessage(Component.translatable("career.huhumn.challenge.missed"));
            }
        }
        syncBoard(player);
    }

    private static void tickStakeout(ServerPlayer player) {
        CompoundTag root = player.getPersistentData();
        if (!root.contains(ROOT_KEY, Tag.TAG_COMPOUND)) return;
        CompoundTag data = root.getCompound(ROOT_KEY);
        if (!data.hasUUID(ACTIVE_TARGET) || data.getBoolean("StakeoutComplete")) return;
        int complication = clampComplication(data.getInt("ActiveComplication"));
        if (!(player.serverLevel().getEntity(data.getUUID(ACTIVE_TARGET)) instanceof HumanNpcEntity target)
                || !isStakeoutObservationValid(player, target, complication)) {
            return;
        }

        int progress = Math.min(STAKEOUT_REQUIRED_TICKS, nonNegative(data, "StakeoutTicks"));
        if (progress >= STAKEOUT_REQUIRED_TICKS) return;
        int next = progress + 1;
        data.putInt("StakeoutTicks", next);
        if (next >= STAKEOUT_REQUIRED_TICKS) {
            data.putBoolean("StakeoutComplete", true);
            player.sendSystemMessage(Component.translatable(
                    "career.huhumn.stakeout.complete",
                    STAKEOUT_REWARD_CREDITS, STAKEOUT_REWARD_XP));
            syncBoard(player);
        } else if (next % 20 == 0) {
            syncBoard(player);
        }
    }

    private static boolean isStakeoutObservationValid(ServerPlayer player, HumanNpcEntity target,
                                                       int complication) {
        int suspicionLimit = complication == COMPLICATION_WATCHFUL ? 18 : 35;
        if (!target.isAlive() || target.isPoliceOfficer() || target.isAmbientPopulation()
                || target.isSurrendering() || !target.isWithinDailyActivityWindow()
                || !player.isCrouching() || player.isSprinting()
                || !player.isUsingItem() || !player.getUseItem().is(Items.SPYGLASS)
                || !player.hasLineOfSight(target) || target.getSuspicionOf(player) > suspicionLimit) {
            return false;
        }

        Vec3 toTarget = target.getEyePosition().subtract(player.getEyePosition());
        double distanceSqr = toTarget.lengthSqr();
        if (distanceSqr < 144.0D || distanceSqr > 2304.0D) return false;
        return player.getLookAngle().dot(toTarget.normalize()) >= 0.985D;
    }

    /**
     * Called from the normal NPC death event. The target's own death is never cancelled or replaced,
     * so other mods (including Visceral) retain their ordinary death/ragdoll lifecycle.
     *
     * Iterate all connected players, not only players in the target's dimension: the contractor
     * may have travelled elsewhere while the target was killed. The NPC UUID is globally unique
     * for the save, so the accepted contract follows that exact entity if it changes dimensions.
     */
    public static void onTargetDeath(ServerLevel level, HumanNpcEntity deceased, Player attacker) {
        for (ServerPlayer player : level.getServer().getPlayerList().getPlayers()) {
            CompoundTag data = getData(player);
            if (!data.hasUUID(ACTIVE_TARGET)
                    || !data.getUUID(ACTIVE_TARGET).equals(deceased.getUUID())) {
                continue;
            }

            String targetName = safeName(deceased.getNpcName());
            if (attacker == null || !attacker.getUUID().equals(player.getUUID())) {
                increment(data, "Failed");
                data.putInt("CurrentStreak", 0);
                clearActive(data);
                player.sendSystemMessage(Component.translatable("career.huhumn.failed", targetName));
                syncBoard(player);
                continue;
            }

            // Crowded streets retain a wider witness-memory search and visible-scene radius.
            int complication = data.contains("ActiveComplication")
                    ? clampComplication(data.getInt("ActiveComplication")) : COMPLICATION_STANDARD;
            double witnessRadius = complication == COMPLICATION_CROWDED ? 80.0D : 64.0D;
            double witnessRadiusSquared = witnessRadius * witnessRadius;
            double observerRadiusSquared = complication == COMPLICATION_CROWDED ? 676.0D : 324.0D;
            List<HumanNpcEntity> memoryWitnesses = level.getEntitiesOfClass(
                    HumanNpcEntity.class,
                    deceased.getBoundingBox().inflate(witnessRadius),
                    witness -> witness != deceased && witness.isAlive() && !witness.isPoliceOfficer()
                            && witness.distanceToSqr(deceased) <= witnessRadiusSquared
            );
            List<HumanNpcEntity> sceneObservers = memoryWitnesses.stream()
                    .filter(witness -> witness.distanceToSqr(deceased) <= observerRadiusSquared
                            && witness.hasLineOfSight(deceased))
                    .toList();
            long acceptedAt = data.contains("AcceptedAt")
                    ? data.getLong("AcceptedAt") : Long.MIN_VALUE;
            boolean identified = memoryWitnesses.stream().anyMatch(witness ->
                    witness.hasIdentifiedPlayerSince(attacker, acceptedAt));
            boolean alerted = memoryWitnesses.stream().anyMatch(witness ->
                    witness.hasRecentSuspicionOf(attacker, acceptedAt, 70));
            boolean routineBonusEarned = data.contains(ACTIVE_ROUTINE)
                    && data.getInt(ACTIVE_ROUTINE) == deceased.getRoutine().ordinal()
                    && deceased.isWithinDailyActivityWindow();
            String grade;
            int reward = nonNegative(data, ACTIVE_REWARD);
            int xp;
            if (identified || alerted) {
                grade = "exposed";
                reward = Math.max(20, reward / 2);
                xp = 15;
                increment(data, "Exposed");
            } else if (!sceneObservers.isEmpty()) {
                grade = "clean";
                xp = 30;
                increment(data, "Clean");
            } else {
                grade = "ghost";
                reward = Math.min(100_000, reward + 50);
                xp = 45;
                increment(data, "Ghost");
            }

            boolean stakeoutBonusEarned = data.getBoolean("StakeoutComplete");
            if (routineBonusEarned) {
                reward = Math.min(100_000, reward + ROUTINE_CONTRACT_BONUS);
            }
            if (stakeoutBonusEarned) {
                reward = Math.min(100_000, reward + STAKEOUT_REWARD_CREDITS);
                xp = Math.min(100_000, xp + STAKEOUT_REWARD_XP);
            }
            int tier = data.contains("ActiveTier") ? clampTier(data.getInt("ActiveTier")) : 0;
            int challenge = data.contains("ActiveChallenge") ? clampChallenge(data.getInt("ActiveChallenge")) : 3;
            boolean challengeComplete = switch (challenge) {
                case 0 -> stakeoutBonusEarned;
                case 1 -> routineBonusEarned;
                case 2 -> "ghost".equals(grade);
                default -> false;
            };
            int challengeCredits = challengeComplete
                    ? Math.max(10, reward * challengeRewardPercent(challenge) / 100) : 0;
            int challengeXp = challengeComplete ? challengeExperienceBonus(challenge) : 0;
            reward = Math.min(100_000, reward + challengeCredits);
            xp = Math.min(100_000, xp + tierExperienceBonus(tier) + challengeXp);
            data.putBoolean("PendingChallengeActive", challenge <= 2);
            data.putBoolean("PendingChallengeComplete", challengeComplete);
            data.putInt("PendingChallengeCredits", challengeCredits);
            data.putInt("PendingChallengeXp", challengeXp);
            // Complete the contract only after the player leaves the scene.
            data.putBoolean("ExtractionActive", true);
            data.putInt("PendingReward", reward);
            data.putInt("PendingXp", xp);
            data.putString("PendingGrade", grade);
            data.putBoolean("PendingRoutineBonus", routineBonusEarned);
            data.putBoolean("PendingStakeoutBonus", stakeoutBonusEarned);
            data.putString("ExtractionDimension", level.dimension().location().toString());
            data.putDouble("ExtractionX", deceased.getX());
            data.putDouble("ExtractionY", deceased.getY());
            data.putDouble("ExtractionZ", deceased.getZ());
            data.putLong("ExtractionDeadline", level.getGameTime() + EXTRACTION_TIME_LIMIT_TICKS);
            player.sendSystemMessage(Component.translatable(
                    "career.huhumn.extraction_started", targetName,
                    EXTRACTION_RADIUS_BLOCKS, EXTRACTION_TIME_LIMIT_TICKS / 20));
            syncBoard(player);
        }
    }


    /** Read career XP without creating a new career record for players who have not opened the board. */
    public static int getExperience(Player player) {
        if (player == null) return 0;
        CompoundTag root = player.getPersistentData();
        if (!root.contains(ROOT_KEY, Tag.TAG_COMPOUND)) return 0;
        return nonNegative(root.getCompound(ROOT_KEY), "Experience");
    }

    /** Adds robbery cash to the persistent career wallet without treating it as contract XP. */
    public static int awardStreetRobberyCredits(ServerPlayer player, int requestedAmount) {
        int awarded = Math.max(0, Math.min(100, requestedAmount));
        if (awarded <= 0) return 0;
        CompoundTag data = getData(player);
        add(data, "Credits", awarded);
        syncBoard(player);
        return awarded;
    }

    /** One small credit for recycling paper or cups, up to five times per game day. */
    public static int awardRecyclingCredit(ServerPlayer player, long gameTime) {
        final int dailyLimit = 5;
        CompoundTag data = getData(player);
        long day = Math.floorDiv(Math.max(0L, gameTime), 24_000L);
        if (!data.contains("RecyclingDay") || data.getLong("RecyclingDay") != day) {
            data.putLong("RecyclingDay", day);
            data.putInt("RecyclingCount", 0);
        }
        int used = nonNegative(data, "RecyclingCount");
        if (used >= dailyLimit) {
            player.sendSystemMessage(Component.translatable("city.huhumn.recycle.limit", dailyLimit));
            return 0;
        }
        used++;
        data.putInt("RecyclingCount", used);
        add(data, "Credits", 1);
        player.sendSystemMessage(Component.translatable("city.huhumn.recycle.success", used, dailyLimit));
        syncBoard(player);
        return 1;
    }

    /**
     * Claims the town's daily paper from any mailbox. The claim is per-player and
     * saved in persistent data, so breaking/replacing a mailbox cannot reset it.
     * A full inventory does not consume the daily claim.
     */
    public static boolean claimDailyNewspaper(ServerPlayer player, long gameTime) {
        CompoundTag data = getData(player);
        long day = Math.floorDiv(Math.max(0L, gameTime), 24_000L);
        if (data.contains("MailboxDay") && data.getLong("MailboxDay") == day) {
            player.sendSystemMessage(Component.translatable("city.huhumn.mailbox.already_claimed"));
            return false;
        }
        ItemStack newspaper = new ItemStack(Huhumn.CITY_NEWSPAPER.get());
        if (!player.getInventory().add(newspaper)) {
            player.sendSystemMessage(Component.translatable("city.huhumn.mailbox.inventory_full"));
            return false;
        }
        data.putLong("MailboxDay", day);
        player.sendSystemMessage(Component.translatable("city.huhumn.mailbox.delivered"));
        return true;
    }

    /**
     * Server-authoritative armory purchase. The client sends only a whitelisted ID;
     * price, unlock level and the item stack are selected here after inventory validation.
     */
    public static boolean purchaseGear(ServerPlayer player, String gearId) {
        GearSpec spec = gearSpec(gearId);
        CompoundTag data = getData(player);
        if (spec == null) {
            player.sendSystemMessage(Component.translatable("career.huhumn.shop.unknown"));
            syncBoard(player);
            return false;
        }
        boolean creative = player.getAbilities().instabuild;
        int experience = nonNegative(data, "Experience");
        int credits = nonNegative(data, "Credits");
        if (!creative && experience < spec.requiredExperience()) {
            player.sendSystemMessage(Component.translatable(
                    "career.huhumn.shop.locked", spec.requiredExperience()));
            syncBoard(player);
            return false;
        }
        if (!creative && credits < spec.cost()) {
            player.sendSystemMessage(Component.translatable(
                    "career.huhumn.shop.not_enough", spec.cost(), credits));
            syncBoard(player);
            return false;
        }
        ItemStack stack = new ItemStack(spec.item(), spec.count());
        if (!player.getInventory().add(stack)) {
            player.sendSystemMessage(Component.translatable("career.huhumn.shop.full"));
            syncBoard(player);
            return false;
        }
        int paid = creative ? 0 : spec.cost();
        if (!creative) data.putInt("Credits", credits - paid);
        player.sendSystemMessage(Component.translatable(
                "career.huhumn.shop.bought",
                Component.translatable("item.huhumn." + gearId), paid));
        syncBoard(player);
        return true;
    }

    private static GearSpec gearSpec(String id) {
        return switch (id == null ? "" : id) {
            case "tactical_helmet" -> new GearSpec(Huhumn.TACTICAL_HELMET.get(), 1, 75, 0);
            case "city_cap" -> new GearSpec(Huhumn.CITY_CAP.get(), 1, 40, 0);
            case "gambler_hat" -> new GearSpec(Huhumn.GAMBLER_HAT.get(), 1, 65, 0);
            case "urban_mask" -> new GearSpec(Huhumn.URBAN_MASK.get(), 1, 75, 0);
            case "urban_hoodie" -> new GearSpec(Huhumn.URBAN_HOODIE.get(), 1, 125, 0);
            case "undercover_jacket" -> new GearSpec(Huhumn.UNDERCOVER_JACKET.get(), 1, 155,
                    CareerProgression.thresholdForRank(2));
            case "cargo_trousers" -> new GearSpec(Huhumn.URBAN_CARGO_TROUSERS.get(), 1, 95,
                    CareerProgression.thresholdForRank(1));
            case "witness_envelope" -> new GearSpec(Huhumn.WITNESS_ENVELOPE.get(), 1, 65,
                    CareerProgression.thresholdForRank(2));
            case "burner_phone" -> new GearSpec(Huhumn.BURNER_PHONE.get(), 1, 120, 0);
            case "combat_boots" -> new GearSpec(Huhumn.COMBAT_BOOTS.get(), 1, 110,
                    CareerProgression.thresholdForRank(1));
            case "field_trousers" -> new GearSpec(Huhumn.FIELD_TROUSERS.get(), 1, 150,
                    CareerProgression.thresholdForRank(2));
            case "ballistic_vest" -> new GearSpec(Huhumn.BALLISTIC_VEST.get(), 1, 280,
                    CareerProgression.thresholdForRank(3));
            case "first_aid_kit" -> new GearSpec(Huhumn.FIRST_AID_KIT.get(), 1, 45,
                    CareerProgression.thresholdForRank(2));
            case "adrenaline_injector" -> new GearSpec(Huhumn.ADRENALINE_INJECTOR.get(), 1, 90,
                    CareerProgression.thresholdForRank(4));
            case "spyglass" -> new GearSpec(Items.SPYGLASS, 1, 65,
                    CareerProgression.thresholdForRank(1));
            case "cigarette" -> new GearSpec(Huhumn.CIGARETTE.get(), 8, 22, 0);
            case "coffee" -> new GearSpec(Huhumn.COFFEE.get(), 1, 12, 0);
            case "newspaper" -> new GearSpec(Huhumn.CITY_NEWSPAPER.get(), 1, 5, 0);
            default -> null;
        };
    }

    private record GearSpec(Item item, int count, int cost, int requiredExperience) {}

    public static int tierRewardPercent(int tier) {
        return switch (clampTier(tier)) { case 1 -> 135; case 2 -> 175; case 3 -> 225; default -> 100; };
    }
    public static int tierExperienceBonus(int tier) {
        return switch (clampTier(tier)) { case 1 -> 10; case 2 -> 22; case 3 -> 38; default -> 0; };
    }
    public static int challengeRewardPercent(int challenge) {
        return switch (clampChallenge(challenge)) { case 0 -> 25; case 1 -> 30; case 2 -> 40; default -> 0; };
    }
    public static int challengeExperienceBonus(int challenge) {
        return switch (clampChallenge(challenge)) { case 0 -> 15; case 1 -> 20; case 2 -> 25; default -> 0; };
    }
    public static String tierTranslationKey(int tier) {
        return "career.huhumn.tier." + switch (clampTier(tier)) {
            case 1 -> "professional"; case 2 -> "elite"; case 3 -> "black"; default -> "street";
        };
    }
    public static String challengeTranslationKey(int challenge) {
        return "career.huhumn.challenge." + switch (clampChallenge(challenge)) {
            case 0 -> "stakeout"; case 1 -> "routine"; case 2 -> "ghost"; default -> "none";
        };
    }
    public static String activityTranslationKey(int activityCount) {
        int count = clampActivityCount(activityCount);
        return "career.huhumn.activity." + (count >= 6 ? "busy" : count >= 3 ? "steady" : "quiet");
    }
    public static String complicationTranslationKey(int complication) {
        return "career.huhumn.complication." + switch (clampComplication(complication)) {
            case COMPLICATION_CROWDED -> "crowded";
            case COMPLICATION_WATCHFUL -> "watchful";
            case COMPLICATION_PATROL -> "patrol";
            default -> "standard";
        };
    }
    private static int clampActivityCount(int count) { return Math.max(0, Math.min(12, count)); }
    private static int clampComplication(int complication) { return Math.max(0, Math.min(3, complication)); }
    private static int clampTier(int tier) { return Math.max(0, Math.min(3, tier)); }
    private static int clampChallenge(int challenge) { return Math.max(0, Math.min(3, challenge)); }

    private static void syncBoard(ServerPlayer player) {
        Huhumn.NETWORK.send(PacketDistributor.PLAYER.with(() -> player),
                new ContractBoardDataPacket(createBoard(player)));
    }

    /** Copies career progress to the replacement player after death/respawn. */
    public static void copyOnClone(Player original, Player replacement, boolean wasDeath) {
        CompoundTag oldRoot = original.getPersistentData();
        if (oldRoot.contains(ROOT_KEY, Tag.TAG_COMPOUND)) {
            CompoundTag career = oldRoot.getCompound(ROOT_KEY).copy();
            if (wasDeath && career.getBoolean("ExtractionActive")) {
                increment(career, "Failed");
                career.putInt("CurrentStreak", 0);
                clearActive(career);
                if (replacement instanceof ServerPlayer serverPlayer) {
                    serverPlayer.sendSystemMessage(Component.translatable("career.huhumn.extraction_death"));
                }
            }
            replacement.getPersistentData().put(ROOT_KEY, career);
        }
    }

    private static CompoundTag getData(ServerPlayer player) {
        CompoundTag root = player.getPersistentData();
        if (!root.contains(ROOT_KEY, Tag.TAG_COMPOUND)) {
            root.put(ROOT_KEY, new CompoundTag());
        }
        return root.getCompound(ROOT_KEY);
    }

    private static int nonNegative(CompoundTag data, String key) {
        return Math.max(0, data.getInt(key));
    }

    private static void increment(CompoundTag data, String key) {
        add(data, key, 1);
    }

    private static void add(CompoundTag data, String key, int amount) {
        long next = (long) nonNegative(data, key) + Math.max(0, amount);
        data.putInt(key, (int) Math.min(Integer.MAX_VALUE, next));
    }

    private static String safeName(String value) {
        if (value == null || value.isBlank()) return "Unknown";
        return value.length() <= MAX_NAME_LENGTH ? value : value.substring(0, MAX_NAME_LENGTH);
    }

    private static void clearActive(CompoundTag data) {
        data.remove(ACTIVE_TARGET);
        // Clean up this legacy field from contracts created by older versions.
        data.remove(LEGACY_ACTIVE_DIMENSION);
        data.remove(ACTIVE_REWARD);
        data.remove("ActiveTier");
        data.remove("ActiveChallenge");
        data.remove("ActiveActivityCount");
        data.remove("ActiveComplication");
        data.remove(ACTIVE_NAME);
        data.remove(ACTIVE_ROUTINE);
        data.remove("StakeoutTicks");
        data.remove("StakeoutComplete");
        data.remove("AcceptedAt");
        data.remove("ExtractionActive");
        data.remove("PendingReward");
        data.remove("PendingXp");
        data.remove("PendingGrade");
        data.remove("PendingRoutineBonus");
        data.remove("PendingStakeoutBonus");
        data.remove("PendingChallengeActive");
        data.remove("PendingChallengeComplete");
        data.remove("PendingChallengeCredits");
        data.remove("PendingChallengeXp");
        data.remove("ExtractionDimension");
        data.remove("ExtractionX");
        data.remove("ExtractionY");
        data.remove("ExtractionZ");
        data.remove("ExtractionDeadline");
    }
}
