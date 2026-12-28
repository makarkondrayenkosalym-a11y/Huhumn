package ru.huhumn.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import ru.huhumn.population.UrbanPopulationManager;

/**
 * District marker for temporary ambient civilians. Its work is scheduled by the
 * vanilla block-tick queue, so idle hubs do not run a block-entity ticker each tick.
 */
public final class CityPopulationHubBlock extends Block {
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final BooleanProperty ACTIVE = BooleanProperty.create("active");
    private static final VoxelShape SHAPE = Shapes.box(0.125D, 0.0D, 0.125D,
            0.875D, 1.0D, 0.875D);

    public CityPopulationHubBlock() {
        super(BlockBehaviour.Properties.of()
                .strength(3.0F, 6.0F)
                .sound(SoundType.METAL)
                .noOcclusion()
                .lightLevel(state -> state.getValue(ACTIVE) ? 4 : 0));
        registerDefaultState(stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(ACTIVE, true));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, ACTIVE);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos,
                        BlockState oldState, boolean isMoving) {
        super.onPlace(state, level, pos, oldState, isMoving);
        if (!level.isClientSide && state.getValue(ACTIVE) && oldState.getBlock() != this) {
            // First arrival is deliberately delayed and staggered between nearby hubs.
            level.scheduleTick(pos, this, 200 + Math.floorMod(pos.hashCode(), 240));
        }
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!state.getValue(ACTIVE)) {
            return;
        }

        UrbanPopulationManager.SpawnAttemptResult result =
                UrbanPopulationManager.trySpawnFromAnchor(level, pos);
        if (result == UrbanPopulationManager.SpawnAttemptResult.RETRY_SOON) {
            // Another hub currently owns the shared district-scan token. Retry this hub
            // shortly instead of making it wait a full population interval.
            int retry = UrbanPopulationManager.getScanRetryTicks()
                    + Math.floorMod(pos.hashCode(), 10);
            level.scheduleTick(pos, this, retry);
            return;
        }

        int interval = UrbanPopulationManager.getSpawnIntervalTicks();
        int stagger = Math.floorMod(pos.hashCode(), 60);
        level.scheduleTick(pos, this, interval + stagger);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide) {
            return InteractionResult.sidedSuccess(true);
        }

        BlockState updated = state.cycle(ACTIVE);
        level.setBlock(pos, updated, 3);
        if (updated.getValue(ACTIVE)) {
            level.scheduleTick(pos, this, 40 + Math.floorMod(pos.hashCode(), 80));
        }

        player.displayClientMessage(Component.translatable(updated.getValue(ACTIVE)
                ? "block.huhumn.city_population_hub.enabled"
                : "block.huhumn.city_population_hub.disabled"), true);
        return InteractionResult.sidedSuccess(false);
    }
}
