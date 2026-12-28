package ru.huhumn.police;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import ru.huhumn.Huhumn;
import ru.huhumn.entity.HumanNpcEntity;
import ru.huhumn.police.CrimeCaseSavedData;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import java.util.List;

/**
 * Session-toggleable local police response. Officers are ordinary Huhumn humans with a
 * dedicated uniform/role flag; dispatch never force-loads chunks or creates a world-wide alarm.
 */
public final class PoliceManager {
    private static final long DISPATCH_COOLDOWN_TICKS = 1200L;
    private static final int MAX_OFFICERS_NEAR_SCENE = 6;
    private static final int MAX_TRACKED_SUSPECTS = 256;
    private static final long UNIDENTIFIED_SCENE_COOLDOWN_TICKS = 1200L;
    private static final int MAX_TRACKED_UNIDENTIFIED_AREAS = 256;
    private static final Map<UUID, Long> LAST_DISPATCH_BY_PLAYER =
            new LinkedHashMap<>(32, 0.75F, true);
    private static final Map<String, Long> LAST_UNIDENTIFIED_REPORT_BY_AREA =
            new LinkedHashMap<>(32, 0.75F, true);
    private static volatile Boolean commandOverride;

    private PoliceManager() {
    }

    /** Police dispatch is opt-in; operators can enable it for the current server session. */
    public static boolean isEnabled() {
        Boolean override = commandOverride;
        return override != null && override;
    }

    public static void setEnabled(boolean enabled) {
        commandOverride = enabled;
    }

    public static void clearOverride() {
        commandOverride = null;
        LAST_DISPATCH_BY_PLAYER.clear();
        LAST_UNIDENTIFIED_REPORT_BY_AREA.clear();
    }

    private static void trimDispatchMap() {
        while (LAST_DISPATCH_BY_PLAYER.size() > MAX_TRACKED_SUSPECTS) {
            java.util.Iterator<UUID> iterator = LAST_DISPATCH_BY_PLAYER.keySet().iterator();
            if (!iterator.hasNext()) return;
            iterator.next();
            iterator.remove();
        }
    }

    private static void trimUnidentifiedReports() {
        while (LAST_UNIDENTIFIED_REPORT_BY_AREA.size() > MAX_TRACKED_UNIDENTIFIED_AREAS) {
            java.util.Iterator<String> iterator = LAST_UNIDENTIFIED_REPORT_BY_AREA.keySet().iterator();
            if (!iterator.hasNext()) return;
            iterator.next();
            iterator.remove();
        }
    }

    /**
     * A civilian saw the death scene but could not identify the offender.
     * Officers investigate the location without receiving a suspect target.
     * The per-chunk cooldown keeps crowds and repeated incidents from spawning endless patrols.
     */
    public static int reportUnidentifiedCrime(ServerLevel level, Vec3 scene, String crimeType) {
        return reportUnidentifiedCrime(level, scene, crimeType, List.of());
    }

    public static int reportUnidentifiedCrime(ServerLevel level, Vec3 scene, String crimeType,
                                              List<HumanNpcEntity> witnesses) {
        if (!isEnabled() || scene == null) return 0;

        long now = level.getGameTime();
        BlockPos sceneBlock = BlockPos.containing(scene);
        String areaKey = level.dimension().location() + ":"
                + (sceneBlock.getX() >> 4) + ":" + (sceneBlock.getZ() >> 4);
        Long lastReport = LAST_UNIDENTIFIED_REPORT_BY_AREA.get(areaKey);
        if (lastReport != null && now >= lastReport
                && now - lastReport < UNIDENTIFIED_SCENE_COOLDOWN_TICKS) {
            return 0;
        }

        LAST_UNIDENTIFIED_REPORT_BY_AREA.put(areaKey, now);
        trimUnidentifiedReports();
        CrimeCaseSavedData caseData = CrimeCaseSavedData.get(level);
        int caseId = caseData.createCase(level, scene, crimeType, null, false);
        caseData.addWitnessStatements(caseId, witnesses, List.of(), scene);
        int spawned = dispatchInternal(level, scene, null, 2, MAX_OFFICERS_NEAR_SCENE, caseId);
        caseData.markDispatched(caseId, spawned);
        if (spawned > 0) {
            Component crime = Component.translatable("crime.huhumn." + safeCrimeKey(crimeType));
            Component message = Component.translatable("event.huhumn.police_investigating", crime);
            Component caseNotice = Component.translatable("event.huhumn.police_case_opened", caseId);
            for (Player nearby : level.players()) {
                if (nearby.distanceToSqr(scene) <= 48.0D * 48.0D) {
                    nearby.sendSystemMessage(message);
                    nearby.sendSystemMessage(caseNotice);
                }
            }
        }
        return spawned;
    }

    /**
     * Called only after a civilian has actually identified the offender. A per-player cooldown
     * prevents a crowd or repeated damage ticks from summoning an endless police force.
     */
    public static int reportCrime(ServerLevel level, Player suspect, Vec3 scene, String crimeType) {
        return reportCrime(level, suspect, scene, crimeType, List.of(), List.of());
    }

    public static int reportCrime(ServerLevel level, Player suspect, Vec3 scene, String crimeType,
                                  List<HumanNpcEntity> witnesses,
                                  List<HumanNpcEntity> identifyingWitnesses) {
        if (!isEnabled() || suspect == null || !suspect.isAlive()) return 0;

        long now = level.getGameTime();
        Long lastDispatch = LAST_DISPATCH_BY_PLAYER.get(suspect.getUUID());
        if (lastDispatch != null && now >= lastDispatch
                && now - lastDispatch < DISPATCH_COOLDOWN_TICKS) {
            return 0;
        }

        CrimeCaseSavedData caseData = CrimeCaseSavedData.get(level);
        int caseId = caseData.createCase(level, scene, crimeType, suspect, true);
        caseData.addWitnessStatements(caseId, witnesses, identifyingWitnesses, scene);
        int spawned = dispatchInternal(level, scene, suspect, 2, MAX_OFFICERS_NEAR_SCENE, caseId);
        caseData.markDispatched(caseId, spawned);
        if (spawned > 0) {
            LAST_DISPATCH_BY_PLAYER.put(suspect.getUUID(), now);
            trimDispatchMap();

            Component crime = Component.translatable("crime.huhumn." + safeCrimeKey(crimeType));
            Component message = Component.translatable("event.huhumn.police_dispatched", crime);
            Component caseNotice = Component.translatable("event.huhumn.police_case_opened", caseId);
            for (Player nearby : level.players()) {
                if (nearby.distanceToSqr(scene) <= 48.0D * 48.0D) {
                    nearby.sendSystemMessage(message);
                    nearby.sendSystemMessage(caseNotice);
                }
            }
        }
        return spawned;
    }

    private static String safeCrimeKey(String crimeType) {
        return switch (crimeType) {
            case "assault", "robbery", "threat", "murder" -> crimeType;
            default -> "incident";
        };
    }

    /**
     * Completes a surrender without deleting inventory or teleporting the player.
     * The short restraint is saved on the player, and all nearby officers stop pursuing.
     */
    public static boolean completeArrest(ServerLevel level, Player suspect,
                                         HumanNpcEntity arrestingOfficer) {
        if (suspect == null || !suspect.isAlive() || suspect.isSpectator()
                || arrestingOfficer == null || !arrestingOfficer.isPoliceOfficer()) {
            return false;
        }

        long now = level.getGameTime();
        long arrestedUntil = suspect.getPersistentData().getLong("HuhumnArrestedUntil");
        if (arrestedUntil > now) return false;

        suspect.getPersistentData().putLong("HuhumnArrestedUntil", now + 120L);
        suspect.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 120, 6, false, false, true));
        suspect.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 120, 0, false, false, true));
        suspect.addEffect(new MobEffectInstance(MobEffects.GLOWING, 80, 0, false, false, true));

        Component notice = Component.translatable("event.huhumn.police_arrested",
                suspect.getDisplayName(), arrestingOfficer.getDisplayName());
        for (Player nearby : level.players()) {
            if (nearby.distanceToSqr(suspect) <= 32.0D * 32.0D
                    && !nearby.getUUID().equals(suspect.getUUID())) {
                nearby.sendSystemMessage(notice);
            }
        }
        suspect.sendSystemMessage(Component.translatable("event.huhumn.police_arrested_you"));
        int closedCases = CrimeCaseSavedData.get(level).closeCasesForSuspect(suspect.getUUID(), "arrested");
        if (closedCases > 0) {
            suspect.sendSystemMessage(Component.translatable("event.huhumn.police_cases_closed", closedCases));
        }

        AABB responseArea = new AABB(
                suspect.getX() - 48.0D, suspect.getY() - 24.0D, suspect.getZ() - 48.0D,
                suspect.getX() + 48.0D, suspect.getY() + 24.0D, suspect.getZ() + 48.0D);
        for (HumanNpcEntity officer : level.getEntitiesOfClass(
                HumanNpcEntity.class, responseArea,
                npc -> npc.isAlive() && npc.isPoliceOfficer())) {
            officer.endPolicePursuit();
        }
        return true;
    }

    /** Manual operator dispatch. A null suspect creates officers who patrol the area. */
    public static int dispatch(ServerLevel level, Vec3 origin, Player suspect,
                               int requested, int localCap) {
        return dispatchInternal(level, origin, suspect, requested, localCap, 0);
    }

    private static int dispatchInternal(ServerLevel level, Vec3 origin, Player suspect,
                                         int requested, int localCap, int caseId) {
        int wanted = Math.max(1, Math.min(6, requested));
        int cap = Math.max(1, Math.min(MAX_OFFICERS_NEAR_SCENE, localCap));
        AABB area = new AABB(
                origin.x - 48.0D, origin.y - 24.0D, origin.z - 48.0D,
                origin.x + 48.0D, origin.y + 24.0D, origin.z + 48.0D);
        long existing = level.getEntitiesOfClass(HumanNpcEntity.class, area,
                npc -> npc.isAlive() && npc.isPoliceOfficer()).size();
        int amount = Math.min(wanted, Math.max(0, cap - (int) existing));
        int spawned = 0;
        RandomSource random = level.getRandom();

        for (int i = 0; i < amount; i++) {
            BlockPos spawnPos = findStreetPosition(level, origin, random);
            if (spawnPos == null) break;

            HumanNpcEntity officer = Huhumn.HUMAN_NPC.get().create(level);
            if (officer == null) break;
            officer.moveTo(spawnPos.getX() + 0.5D, spawnPos.getY(),
                    spawnPos.getZ() + 0.5D, random.nextFloat() * 360.0F, 0.0F);
            officer.setPoliceOfficer(true);
            officer.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_SWORD));
            if (suspect != null) {
                officer.beginPolicePursuit(suspect);
            } else if (caseId > 0) {
                officer.beginPoliceInvestigation(BlockPos.containing(origin), caseId);
            }

            if (level.noCollision(officer) && level.addFreshEntity(officer)) {
                spawned++;
                if (suspect == null) {
                    officer.getNavigation().moveTo(origin.x, origin.y, origin.z, 1.05D);
                }
            } else {
                officer.discard();
            }
        }
        if (suspect != null && spawned > 0) {
            suspect.sendSystemMessage(Component.translatable("event.huhumn.police_ordered_stop"));
        }
        return spawned;
    }

    /** Called by an officer after a short on-site examination. */
    public static void completeSceneInvestigation(ServerLevel level, int caseId,
                                                   HumanNpcEntity officer) {
        if (level == null || caseId <= 0 || officer == null || !officer.isPoliceOfficer()) return;
        CrimeCaseSavedData data = CrimeCaseSavedData.get(level);
        if (data.markSceneExamined(level, caseId)) {
            CrimeCaseSavedData.CaseRecord record = data.getCase(caseId);
            if (record != null) {
                Component notice = Component.translatable("event.huhumn.police_evidence_collected",
                        caseId, record.getEvidenceScore());
                for (Player nearby : level.players()) {
                    if (nearby.distanceToSqr(officer) <= 32.0D * 32.0D) nearby.sendSystemMessage(notice);
                }
            }
        }
        officer.finishPoliceInvestigation();
    }

    private static BlockPos findStreetPosition(ServerLevel level, Vec3 origin, RandomSource random) {
        int originY = BlockPos.containing(origin).getY();
        for (int attempt = 0; attempt < 28; attempt++) {
            double angle = random.nextDouble() * Math.PI * 2.0D;
            int radius = 13 + random.nextInt(11);
            int x = (int) Math.floor(origin.x + Math.cos(angle) * radius);
            int z = (int) Math.floor(origin.z + Math.sin(angle) * radius);
            BlockPos column = new BlockPos(x, originY, z);
            if (!level.hasChunkAt(column)) continue;

            for (int dy = 0; dy <= 8; dy++) {
                BlockPos above = new BlockPos(x, originY + dy, z);
                if (isSafeStreetPosition(level, above)) return above;
                if (dy > 0) {
                    BlockPos below = new BlockPos(x, originY - dy, z);
                    if (isSafeStreetPosition(level, below)) return below;
                }
            }
        }
        return null;
    }

    private static boolean isSafeStreetPosition(ServerLevel level, BlockPos pos) {
        if (pos.getY() <= level.getMinBuildHeight() + 1
                || pos.getY() >= level.getMaxBuildHeight() - 2
                || !level.hasChunkAt(pos.below())
                || !level.hasChunkAt(pos.above())
                || !level.hasChunkAt(pos.above(2))) {
            return false;
        }
        BlockState floor = level.getBlockState(pos.below());
        BlockState feet = level.getBlockState(pos);
        BlockState head = level.getBlockState(pos.above());
        return floor.isFaceSturdy(level, pos.below(), Direction.UP)
                && feet.isAir() && head.isAir()
                && feet.getFluidState().isEmpty() && head.getFluidState().isEmpty()
                && level.getMaxLocalRawBrightness(pos) >= 4;
    }

    public static int clearNear(ServerLevel level, Vec3 center, double radius) {
        AABB area = new AABB(center.x - radius, center.y - radius, center.z - radius,
                center.x + radius, center.y + radius, center.z + radius);
        int removed = 0;
        for (HumanNpcEntity officer : level.getEntitiesOfClass(
                HumanNpcEntity.class, area, npc -> npc.isAlive() && npc.isPoliceOfficer())) {
            officer.discard();
            removed++;
        }
        return removed;
    }

    public static int countNear(ServerLevel level, Vec3 center, double radius) {
        AABB area = new AABB(center.x - radius, center.y - radius, center.z - radius,
                center.x + radius, center.y + radius, center.z + radius);
        return level.getEntitiesOfClass(HumanNpcEntity.class, area,
                npc -> npc.isAlive() && npc.isPoliceOfficer()).size();
    }
}
