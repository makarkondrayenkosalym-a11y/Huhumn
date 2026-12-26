package ru.huhumn.population;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import ru.huhumn.Huhumn;
import ru.huhumn.entity.HumanNpcEntity;

import java.util.List;

/**
 * Creates a small, temporary human crowd around players in visibly built-up areas.
 *
 * The system deliberately does not search for beds or assign homes: these NPCs are
 * passers-by, not villagers. Hand-placed NPCs continue to use their normal persistence.
 */
@Mod.EventBusSubscriber(modid = Huhumn.MOD_ID)
public final class UrbanPopulationManager {
    public static final ForgeConfigSpec SPEC;

    private static final ForgeConfigSpec.BooleanValue ENABLED;
    // Command changes apply immediately and are scoped to the current server session.
    private static volatile Boolean commandOverride;
    private static final ForgeConfigSpec.IntValue SPAWN_RADIUS;
    private static final ForgeConfigSpec.IntValue MAX_LOCAL_POPULATION;
    private static final ForgeConfigSpec.IntValue SPAWN_INTERVAL_TICKS;
    private static final ForgeConfigSpec.IntValue ATTEMPTS_PER_CHECK;
    private static final ForgeConfigSpec.IntValue MINIMUM_BUILT_BLOCKS;
    private static final ForgeConfigSpec.IntValue DESPAWN_DISTANCE;

    private static final int CITY_SCAN_RADIUS = 5;
    private static final int MIN_PLAYER_DISTANCE = 12;
    private static final double MIN_NPC_SPACING_SQUARED = 64.0D;
    private static final double AMBIENT_MONSTER_CLEARANCE = 10.0D;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        builder.comment(
                "Ambient human crowds for cities and other built-up areas.",
                "This system does not use beds, professions or village POIs."
        ).push("urban_population");

        ENABLED = builder
                .comment("Automatically create temporary passers-by in built-up Overworld areas.")
                .define("enabled", false);
        SPAWN_RADIUS = builder
                .comment("Maximum horizontal distance from a player to a candidate spawn position.")
                .defineInRange("spawn_radius", 40, 16, 96);
        MAX_LOCAL_POPULATION = builder
                .comment("Maximum number of Huhumn NPCs, including hand-placed NPCs, near one player.")
                .defineInRange("max_npcs_near_player", 10, 1, 48);
        SPAWN_INTERVAL_TICKS = builder
                .comment("Minimum interval, in game ticks, between population checks for each player.")
                .defineInRange("spawn_interval_ticks", 100, 20, 1200);
        ATTEMPTS_PER_CHECK = builder
                .comment("Maximum candidate positions checked during one population check.")
                .defineInRange("attempts_per_check", 3, 1, 8);
        MINIMUM_BUILT_BLOCKS = builder
                .comment("Minimum number of nearby constructed blocks required to treat an area as urban. Higher values prevent a lone cabin from being treated as a town.")
                .defineInRange("minimum_built_blocks", 48, 12, 180);
        DESPAWN_DISTANCE = builder
                .comment("Ambient passers-by are removed after no player remains within this distance.")
                .defineInRange("despawn_distance", 80, 32, 256);

        builder.pop();
        SPEC = builder.build();
    }

    private UrbanPopulationManager() {
    }

    public static boolean isEnabled() {
        Boolean override = commandOverride;
        return override != null ? override : ENABLED.get();
    }

    public static void setCommandOverride(boolean enabled) {
        commandOverride = enabled;
    }

    public static void clearCommandOverride() {
        commandOverride = null;
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }

        Player player = event.player;
        if (player.isRemoved() || !player.isAlive()
                || !(player.level() instanceof ServerLevel level)
                || !Level.OVERWORLD.equals(level.dimension())
                || !isEnabled()) {
            return;
        }

        int interval = SPAWN_INTERVAL_TICKS.get();
        long stagger = Math.floorMod((long) player.getUUID().hashCode(), (long) interval);
        if (Math.floorMod(level.getGameTime() + stagger, (long) interval) != 0L) {
            return;
        }

        int radius = SPAWN_RADIUS.get();
        double radiusSquared = (double) radius * radius;
        AABB nearbyBox = player.getBoundingBox().inflate(radius, 20.0D, radius);
        List<HumanNpcEntity> nearbyNpcs = level.getEntitiesOfClass(
                HumanNpcEntity.class,
                nearbyBox,
                HumanNpcEntity::isAlive
        );
        long population = nearbyNpcs.stream()
                .filter(npc -> npc.distanceToSqr(player) <= radiusSquared)
                .count();
        if (population >= MAX_LOCAL_POPULATION.get()) {
            return;
        }

        RandomSource random = player.getRandom();
        BlockPos playerPos = player.blockPosition();
        int attempts = ATTEMPTS_PER_CHECK.get();

        for (int attempt = 0; attempt < attempts; attempt++) {
            int x = playerPos.getX() + random.nextInt(radius * 2 + 1) - radius;
            int z = playerPos.getZ() + random.nextInt(radius * 2 + 1) - radius;
            // Never query heightmaps for unloaded chunks: population must not generate terrain.
            if (!level.hasChunkAt(new BlockPos(x, level.getMinBuildHeight(), z))) {
                continue;
            }
            // Search around the player's street level instead of using the highest surface in
            // the column; otherwise rooftops would be mistaken for sidewalks in tall cities.
            BlockPos candidate = findStreetPosition(level, x, z, playerPos.getY());
            if (candidate == null) {
                continue;
            }

            double candidateDistance = player.distanceToSqr(
                    candidate.getX() + 0.5D, candidate.getY(), candidate.getZ() + 0.5D);
            if (candidateDistance < (double) MIN_PLAYER_DISTANCE * MIN_PLAYER_DISTANCE
                    || candidateDistance > radiusSquared) {
                continue;
            }

            if (!isSafeSpawnPosition(level, candidate)
                    || !isBuiltUpArea(level, candidate, MINIMUM_BUILT_BLOCKS.get())
                    || hasNearbyNpc(nearbyNpcs, candidate)
                    || hasNearbyMonster(level, candidate)) {
                continue;
            }

            HumanNpcEntity npc = Huhumn.HUMAN_NPC.get().create(level);
            if (npc == null) {
                return;
            }

            npc.moveTo(candidate.getX() + 0.5D, candidate.getY(), candidate.getZ() + 0.5D,
                    random.nextFloat() * 360.0F, 0.0F);
            npc.setAmbientPopulation(true);

            if (level.noCollision(npc) && level.addFreshEntity(npc)) {
                return;
            }
            npc.discard();
        }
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

    /**
     * Treats an area as urban when it contains enough solid, non-natural construction
     * within a small street-sized footprint. This supports vanilla and modded building blocks
     * without relying on a particular city mod, structure ID, bed or POI.
     */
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
