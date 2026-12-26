package ru.huhumn.combat;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import ru.huhumn.entity.HumanNpcEntity;

import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Converts successful TaCZ shots into short, local crowd reactions. */
public final class GunfireReactionManager {
    private static final double MAX_HEARD_DISTANCE = 40.0D;
    private static final double THROUGH_WALL_DISTANCE = 24.0D;
    private static final int MAX_REACTING_CIVILIANS = 32;
    private static final int MAX_SPEAKERS_PER_SHOT = 2;
    private static final long SHOOTER_SCAN_COOLDOWN_TICKS = 2L;
    private static final int MAX_TRACKED_SHOOTERS = 512;
    private static final Map<UUID, Long> LAST_SCAN_BY_SHOOTER =
            new LinkedHashMap<>(64, 0.75F, true);

    private GunfireReactionManager() {
    }

    public static void clearForServerStop() {
        LAST_SCAN_BY_SHOOTER.clear();
    }

    private static void trimRecentShooters() {
        while (LAST_SCAN_BY_SHOOTER.size() > MAX_TRACKED_SHOOTERS) {
            Iterator<UUID> iterator = LAST_SCAN_BY_SHOOTER.keySet().iterator();
            if (!iterator.hasNext()) return;
            iterator.next();
            iterator.remove();
        }
    }

    public static void onSuccessfulShot(LivingEntity shooter) {
        if (shooter == null || !shooter.isAlive()
                || !(shooter.level() instanceof ServerLevel level)) return;

        long now = level.getGameTime();
        Long lastScan = LAST_SCAN_BY_SHOOTER.get(shooter.getUUID());
        if (lastScan != null && now >= lastScan
                && now - lastScan < SHOOTER_SCAN_COOLDOWN_TICKS) return;

        LAST_SCAN_BY_SHOOTER.put(shooter.getUUID(), now);
        trimRecentShooters();

        AABB searchArea = shooter.getBoundingBox().inflate(
                MAX_HEARD_DISTANCE, 16.0D, MAX_HEARD_DISTANCE);
        List<HumanNpcEntity> nearby = level.getEntitiesOfClass(
                HumanNpcEntity.class, searchArea,
                npc -> npc.isAlive() && npc != shooter
                        && npc.distanceToSqr(shooter) <= MAX_HEARD_DISTANCE * MAX_HEARD_DISTANCE);
        nearby.sort(Comparator.comparingDouble(npc -> npc.distanceToSqr(shooter)));

        int reacted = 0;
        int remainingSpeakers = MAX_SPEAKERS_PER_SHOT;
        for (HumanNpcEntity civilian : nearby) {
            if (reacted >= MAX_REACTING_CIVILIANS) break;
            boolean visible = civilian.hasLineOfSight(shooter);
            double audibleDistance = visible ? MAX_HEARD_DISTANCE : THROUGH_WALL_DISTANCE;
            if (civilian.distanceToSqr(shooter) > audibleDistance * audibleDistance) continue;

            if (civilian.reactToGunfire(shooter, remainingSpeakers > 0)) remainingSpeakers--;
            reacted++;
        }
    }
}
