package ru.huhumn.population;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.ForgeConfigSpec;
import ru.huhumn.Huhumn;
import ru.huhumn.entity.HumanNpcEntity;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Low-frequency, anchor-driven ambient population for player-built city districts.
 *
 * The old player-centred scanner has intentionally been removed. Only a loaded
 * City Population Hub can request a spawn, and all candidate work stays inside
 * already-loaded chunks. A world-wide cooldown limits the combined spawn rate
 * when a city contains multiple hubs.
 */
public final class UrbanPopulationManager {
    public static final ForgeConfigSpec SPEC;

    @SuppressWarnings("unused")
    private static final ForgeConfigSpec.BooleanValue LEGACY_ENABLED;
    private static final ForgeConfigSpec.BooleanValue ANCHOR_BLOCKS_ENABLED;
    private static final ForgeConfigSpec.IntValue SPAWN_DENSITY;
    private static final ForgeConfigSpec.IntValue SPAWN_RADIUS;
    private static final ForgeConfigSpec.IntValue MAX_LOCAL_POPULATION;
    private static final ForgeConfigSpec.IntValue SPAWN_INTERVAL_TICKS;
    private static final ForgeConfigSpec.IntValue ATTEMPTS_PER_CHECK;
    private static final ForgeConfigSpec.IntValue MINIMUM_BUILT_BLOCKS;
    private static final ForgeConfigSpec.IntValue DESPAWN_DISTANCE;
    private static final ForgeConfigSpec.IntValue GLOBAL_SPAWN_COOLDOWN_TICKS;
    private static final ForgeConfigSpec.IntValue GLOBAL_SCAN_COOLDOWN_TICKS;

    private static final int CITY_SCAN_RADIUS = 5;
    private static final int MIN_ANCHOR_DISTANCE = 12;
    private static final int MIN_PLAYER_DISTANCE = 22;
    private static final int MAX_PLAYER_DISTANCE = 72;
    private static final double MIN_NPC_SPACING_SQUARED = 64.0D;
    private static final double AMBIENT_MONSTER_CLEARANCE = 10.0D;

    // Weak keys avoid retaining a stopped ServerLevel between integrated/server sessions.
    private static final Map<ServerLevel, Long> NEXT_GLOBAL_SPAWN_TIME = new WeakHashMap<>();
    private static final Map<ServerLevel, Long> NEXT_GLOBAL_SCAN_TIME = new WeakHashMap<>();
    private static final int SCAN_RETRY_TICKS = 20;
    private static final int SCAN_RETRY_JITTER_TICKS = 20;
    private static volatile Boolean commandOverride;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        builder.comment(
                "Anchor-driven ambient civilian population for player-built city districts.",
                "No automatic residents are created unless a City Population Hub block is placed and loaded."
        ).push("urban_population");

        LEGACY_ENABLED = builder
                .comment("Deprecated compatibility key. The former player-centred automatic spawner was removed.")
                .define("enabled", false);
        ANCHOR_BLOCKS_ENABLED = builder
                .comment("Allow active City Population Hub blocks to gradually create temporary passers-by.")
                .define("anchor_blocks_enabled", true);
        SPAWN_DENSITY = builder
                .comment("Ambient population multiplier: 1=normal, 2=busy city, 3=dense city (new default). Scales the existing base values below.")
                .defineInRange("spawn_density", 3, 1, 3);
        SPAWN_RADIUS = builder
                .comment("Maximum horizontal spawn distance from a City Population Hub.")
                .defineInRange("spawn_radius", 40, 16, 96);
        MAX_LOCAL_POPULATION = builder
                .comment("Maximum living Huhumn NPCs in one hub's district, including manually placed NPCs.")
                .defineInRange("max_npcs_per_anchor", 16, 1, 32);
        SPAWN_INTERVAL_TICKS = builder
                .comment("Minimum interval between checks for each loaded hub. Initial checks are staggered.")
                .defineInRange("spawn_interval_ticks", 180, 40, 1200);
        ATTEMPTS_PER_CHECK = builder
                .comment("Maximum candidate street positions checked by one hub during one interval.")
                .defineInRange("attempts_per_check", 8, 1, 12);
        MINIMUM_BUILT_BLOCKS = builder
                .comment("Minimum count of constructed blocks near a candidate position.")
                .defineInRange("minimum_built_blocks", 48, 12, 180);
        DESPAWN_DISTANCE = builder
                .comment("Temporary passers-by are removed after no player remains within this distance.")
                .defineInRange("despawn_distance", 80, 32, 256);
        GLOBAL_SPAWN_COOLDOWN_TICKS = builder
                .comment("Minimum time between successful ambient NPC spawns from all hubs in one dimension.")
                .defineInRange("global_spawn_cooldown_ticks", 80, 20, 1200);
        GLOBAL_SCAN_COOLDOWN_TICKS = builder
                .comment("Minimum time between expensive district scans from all hubs in one dimension. Default 2 ticks caps scans at 10 per second.")
                .defineInRange("global_scan_cooldown_ticks", 2, 1, 40);

        builder.pop();
        SPEC = builder.build();
    }

    private UrbanPopulationManager() {
    }

    public static boolean isEnabled() {
        Boolean override = commandOverride;
        return override != null ? override : ANCHOR_BLOCKS_ENABLED.get();
    }

    public static void setCommandOverride(boolean enabled) {
        commandOverride = enabled;
    }

    public static void clearCommandOverride() {
        commandOverride = null;
    }

    public static void clearGlobalSpawnCooldowns() {
        synchronized (NEXT_GLOBAL_SPAWN_TIME) {
            NEXT_GLOBAL_SPAWN_TIME.clear();
        }
        synchronized (NEXT_GLOBAL_SCAN_TIME) {
            NEXT_GLOBAL_SCAN_TIME.clear();
        }
    }

    /**
     * Existing config values remain the user's base tuning; this multiplier makes
     * the density increase take effect even when a world already has an older
     * huhumn-common.toml with the previous values saved in it.
     */
    public static int getSpawnDensityMultiplier() {
        return SPAWN_DENSITY.get();
    }

    public static int getSpawnIntervalTicks() {
        return Math.max(40, (SPAWN_INTERVAL_TICKS.get() / getSpawnDensityMultiplier()) * 3 / 4);
    }

    public static int getSpawnRadius() {
        return Math.min(96, SPAWN_RADIUS.get() + (getSpawnDensityMultiplier() - 1) * 8);
    }

    public static int getMaxLocalPopulation() {
        return Math.min(48, MAX_LOCAL_POPULATION.get() * getSpawnDensityMultiplier()
                + getSpawnDensityMultiplier() * 2);
    }

    public static int getAttemptsPerCheck() {
        return Math.min(16, ATTEMPTS_PER_CHECK.get()
                + (getSpawnDensityMultiplier() - 1) * 4);
    }

    public static int getInitialSpawnDelayTicks(BlockPos anchor) {
        int density = getSpawnDensityMultiplier();
        int baseDelay = Math.max(40, 200 / density);
        int stagger = Math.max(40, 240 / density);
        return baseDelay + Math.floorMod(anchor.hashCode(), stagger);
    }

    public static int getActivationDelayTicks(BlockPos anchor) {
        int density = getSpawnDensityMultiplier();
        int baseDelay = Math.max(20, 40 / density);
        int stagger = Math.max(20, 80 / density);
        return baseDelay + Math.floorMod(anchor.hashCode(), stagger);
    }

    public static int getGlobalScanCooldownTicks() {
        return GLOBAL_SCAN_COOLDOWN_TICKS.get();
    }

    public static int getGlobalSpawnCooldownTicks() {
        return Math.max(10, GLOBAL_SPAWN_COOLDOWN_TICKS.get() / getSpawnDensityMultiplier());
    }

    /**
     * Randomized backoff keeps nearby hubs from retrying in the same fixed phase
     * after competing for the shared district-scan token.
     */
    public static int getScanRetryTicks(RandomSource random) {
        return SCAN_RETRY_TICKS + random.nextInt(SCAN_RETRY_JITTER_TICKS);
    }

    public enum SpawnAttemptResult {
        SKIPPED,
        RETRY_SOON,
        SPAWNED
    }

    /**
     * Called only by a scheduled tick from a loaded City Population Hub. The method
     * never loads/generates chunks and is globally throttled before expensive scans.
     */
    public static SpawnAttemptResult trySpawnFromAnchor(ServerLevel level, BlockPos anchor) {
        if (!isEnabled() || !Level.OVERWORLD.equals(level.dimension())
                || !level.hasChunkAt(anchor)) {
            return SpawnAttemptResult.SKIPPED;
        }

        int radius = getSpawnRadius();
        double radiusSquared = (double) radius * radius;
        double anchorX = anchor.getX() + 0.5D;
        double anchorY = anchor.getY();
        double anchorZ = anchor.getZ() + 0.5D;

        // Only do any district work while a real player is close enough to use it.
        // This keeps unloaded/far-away hubs almost free.
        double activationRadius = radius + MAX_PLAYER_DISTANCE;
        double activationRadiusSquared = activationRadius * activationRadius;
        List<Player> nearbyPlayers = new ArrayList<>();
        for (Player player : level.players()) {
            if (!player.isAlive() || player.isSpectator()
                    || player.distanceToSqr(anchorX, anchorY, anchorZ) > activationRadiusSquared) {
                continue;
            }
            nearbyPlayers.add(player);
        }
        if (nearbyPlayers.isEmpty()) {
            return SpawnAttemptResult.SKIPPED;
        }
        // A shared scan token prevents many loaded hubs from all scanning streets at once.
        if (!claimGlobalScanSlot(level)) {
            return SpawnAttemptResult.RETRY_SOON;
        }

        AABB populationBox = new AABB(anchor).inflate(radius, 24.0D, radius);
        List<HumanNpcEntity> nearbyNpcs = level.getEntitiesOfClass(
                HumanNpcEntity.class, populationBox, HumanNpcEntity::isAlive);
        long population = nearbyNpcs.stream()
                .filter(npc -> npc.distanceToSqr(anchorX, anchorY, anchorZ) <= radiusSquared)
                .count();
        if (population >= getMaxLocalPopulation()) {
            return SpawnAttemptResult.SKIPPED;
        }

        RandomSource random = level.getRandom();
        int maxSpawnRadius = Math.max(MIN_ANCHOR_DISTANCE + 1, radius - 2);
        double minRadiusSquared = (double) MIN_ANCHOR_DISTANCE * MIN_ANCHOR_DISTANCE;
        double maxRadiusSquared = (double) maxSpawnRadius * maxSpawnRadius;

        for (int attempt = 0; attempt < getAttemptsPerCheck(); attempt++) {
            // Uniform radial distribution prevents every spawn from clustering beside the hub.
            double angle = random.nextDouble() * (Math.PI * 2.0D);
            double distance = Math.sqrt(minRadiusSquared
                    + random.nextDouble() * (maxRadiusSquared - minRadiusSquared));
            int x = anchor.getX() + (int) Math.round(Math.cos(angle) * distance);
            int z = anchor.getZ() + (int) Math.round(Math.sin(angle) * distance);

            // hasChunkAt is deliberately used instead of getChunk/getChunkAt.
            if (!level.hasChunkAt(new BlockPos(x, level.getMinBuildHeight(), z))) {
                continue;
            }

            BlockPos candidate = findStreetPosition(level, x, z, anchor.getY());
            if (candidate == null || candidate.distSqr(anchor) > radiusSquared) {
                continue;
            }

            if (!isSafeSpawnPosition(level, candidate)
                    || !isBuiltUpArea(level, candidate, MINIMUM_BUILT_BLOCKS.get())
                    || hasNearbyNpc(nearbyNpcs, candidate)
                    || hasNearbyMonster(level, candidate)
                    || !isHiddenFromPlayers(level, candidate, nearbyPlayers)) {
                continue;
            }

            // Claim a shared rate-limit slot only after a fully valid location was found.
            if (!claimGlobalSpawnSlot(level)) {
                return SpawnAttemptResult.SKIPPED;
            }

            HumanNpcEntity npc = Huhumn.HUMAN_NPC.get().create(level);
            if (npc == null) {
                return SpawnAttemptResult.SKIPPED;
            }

            npc.moveTo(candidate.getX() + 0.5D, candidate.getY(), candidate.getZ() + 0.5D,
                    random.nextFloat() * 360.0F, 0.0F);
            npc.setAmbientPopulation(true);

            if (level.noCollision(npc) && level.addFreshEntity(npc)) {
                return SpawnAttemptResult.SPAWNED;
            }
            npc.discard();
            return SpawnAttemptResult.SKIPPED;
        }
        return SpawnAttemptResult.SKIPPED;
    }

    private static boolean claimGlobalScanSlot(ServerLevel level) {
        synchronized (NEXT_GLOBAL_SCAN_TIME) {
            long now = level.getGameTime();
            long nextAllowed = NEXT_GLOBAL_SCAN_TIME.getOrDefault(level, Long.MIN_VALUE);
            if (now < nextAllowed) {
                return false;
            }
            NEXT_GLOBAL_SCAN_TIME.put(level, now + GLOBAL_SCAN_COOLDOWN_TICKS.get());
            return true;
        }
    }

    private static boolean claimGlobalSpawnSlot(ServerLevel level) {
        synchronized (NEXT_GLOBAL_SPAWN_TIME) {
            long now = level.getGameTime();
            long nextAllowed = NEXT_GLOBAL_SPAWN_TIME.getOrDefault(level, Long.MIN_VALUE);
            if (now < nextAllowed) {
                return false;
            }
            NEXT_GLOBAL_SPAWN_TIME.put(level, now + getGlobalSpawnCooldownTicks());
            return true;
        }
    }

    /**
     * Rejects visible or too-close spawn locations. A position behind the player
     * may be used, but a position inside the forward view is accepted only when
     * a solid block actually occludes the ray to the NPC's head.
     */
    private static boolean isHiddenFromPlayers(ServerLevel level, BlockPos candidate,
                                               List<Player> players) {
        Vec3 target = new Vec3(candidate.getX() + 0.5D,
                candidate.getY() + 1.48D, candidate.getZ() + 0.5D);
        double minDistanceSquared = (double) MIN_PLAYER_DISTANCE * MIN_PLAYER_DISTANCE;
        double maxDistanceSquared = (double) MAX_PLAYER_DISTANCE * MAX_PLAYER_DISTANCE;
        boolean nearAtLeastOnePlayer = false;

        for (Player player : players) {
            double distanceSquared = player.distanceToSqr(target);
            if (distanceSquared < minDistanceSquared) {
                return false;
            }
            if (distanceSquared > maxDistanceSquared) {
                continue;
            }

            nearAtLeastOnePlayer = true;
            Vec3 toTarget = target.subtract(player.getEyePosition());
            double viewDot = player.getLookAngle().dot(toTarget.normalize());
            if (viewDot <= 0.15D) {
                continue; // Behind or well outside the forward camera cone.
            }

            BlockHitResult sight = level.clip(new ClipContext(
                    player.getEyePosition(), target,
                    ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
            if (sight.getType() == HitResult.Type.MISS) {
                return false;
            }
        }
        return nearAtLeastOnePlayer;
    }

    private static BlockPos findStreetPosition(ServerLevel level, int x, int z, int originY) {
        for (int offset = 0; offset <= 8; offset++) {
            BlockPos sameLevel = new BlockPos(x, originY, z);
            if (offset == 0 && isSafeSpawnPosition(level, sameLevel)) {
                return sameLevel;
            }
            if (offset == 0) {
                continue;
            }

            BlockPos above = new BlockPos(x, originY + offset, z);
            if (isSafeSpawnPosition(level, above)) {
                return above;
            }
            BlockPos below = new BlockPos(x, originY - offset, z);
            if (isSafeSpawnPosition(level, below)) {
                return below;
            }
        }
        return null;
    }

    private static boolean isSafeSpawnPosition(ServerLevel level, BlockPos pos) {
        if (!level.hasChunkAt(pos.below()) || !level.hasChunkAt(pos.above())
                || !level.hasChunkAt(pos.above(2))) {
            return false;
        }

        BlockState floor = level.getBlockState(pos.below());
        BlockState feet = level.getBlockState(pos);
        BlockState head = level.getBlockState(pos.above());

        return floor.isFaceSturdy(level, pos.below(), Direction.UP)
                && feet.isAir() && head.isAir()
                && feet.getFluidState().isEmpty() && head.getFluidState().isEmpty()
                && level.getMaxLocalRawBrightness(pos) >= 8
                && level.canSeeSky(pos);
    }

    /** Generic vanilla/modded construction heuristic; no structure ID or POI is required. */
    private static boolean isBuiltUpArea(ServerLevel level, BlockPos center, int requiredBlocks) {
        int builtBlocks = 0;
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        for (int dx = -CITY_SCAN_RADIUS; dx <= CITY_SCAN_RADIUS; dx++) {
            for (int dz = -CITY_SCAN_RADIUS; dz <= CITY_SCAN_RADIUS; dz++) {
                for (int dy = -1; dy <= 1; dy++) {
                    cursor.set(center.getX() + dx, center.getY() + dy, center.getZ() + dz);
                    if (!level.hasChunkAt(cursor)) {
                        return false;
                    }

                    BlockState state = level.getBlockState(cursor);
                    if (isConstructedBlock(level, cursor, state)) {
                        builtBlocks++;
                        if (builtBlocks >= requiredBlocks) {
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }

    private static boolean isConstructedBlock(ServerLevel level, BlockPos pos, BlockState state) {
        if (!state.getFluidState().isEmpty()) {
            return false;
        }

        boolean structural = state.isSolidRender(level, pos)
                || state.isFaceSturdy(level, pos, Direction.UP);
        if (!structural) {
            return false;
        }

        return !state.is(BlockTags.LOGS)
                && !state.is(BlockTags.LEAVES)
                && !state.is(BlockTags.DIRT)
                && !state.is(BlockTags.SAND)
                && !state.is(BlockTags.BASE_STONE_OVERWORLD)
                && !state.is(Blocks.GRASS_BLOCK)
                && !state.is(Blocks.GRAVEL)
                && !state.is(Blocks.CLAY)
                && !state.is(Blocks.ICE)
                && !state.is(Blocks.PACKED_ICE)
                && !state.is(Blocks.BLUE_ICE)
                && !state.is(Blocks.SNOW_BLOCK);
    }

    private static boolean hasNearbyNpc(List<HumanNpcEntity> nearbyNpcs, BlockPos candidate) {
        double x = candidate.getX() + 0.5D;
        double y = candidate.getY();
        double z = candidate.getZ() + 0.5D;
        for (HumanNpcEntity npc : nearbyNpcs) {
            if (npc.distanceToSqr(x, y, z) < MIN_NPC_SPACING_SQUARED) {
                return true;
            }
        }
        return false;
    }

    private static boolean hasNearbyMonster(ServerLevel level, BlockPos candidate) {
        AABB clearance = new AABB(candidate).inflate(AMBIENT_MONSTER_CLEARANCE);
        return !level.getEntitiesOfClass(Monster.class, clearance, Monster::isAlive).isEmpty();
    }

    /** Called occasionally by ambient NPCs; hand-placed NPCs are never removed by this rule. */
    public static boolean shouldDespawnAmbient(HumanNpcEntity npc) {
        double distance = DESPAWN_DISTANCE.get();
        double maxDistanceSquared = distance * distance;
        for (Player player : npc.level().players()) {
            if (player.isAlive() && npc.distanceToSqr(player) <= maxDistanceSquared) {
                return false;
            }
        }
        return true;
    }
}
