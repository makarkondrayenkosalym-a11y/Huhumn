package ru.huhumn.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import ru.huhumn.Huhumn;
import ru.huhumn.career.CareerManager;
import ru.huhumn.entity.BenchSeatEntity;
import ru.huhumn.entity.HumanNpcEntity;

import java.util.List;

/** Vanilla-scale city furniture with small, useful interactions. */
public class CityPropBlock extends Block {
    public enum Kind { BENCH, TRASH_BIN, STREET_LAMP, BUS_STOP_SIGN, TRAFFIC_CONE, MAILBOX, FIRE_HYDRANT, PARKING_METER }
    static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    private final Kind kind;

    public boolean isBenchBlock() {
        return kind == Kind.BENCH;
    }

    public Direction getBenchFacing(BlockState state) {
        return isBenchBlock() && state.hasProperty(FACING) ? state.getValue(FACING) : null;
    }

    protected CityPropBlock(Kind kind, Properties properties) {
        super(properties);
        this.kind = kind;
        BlockState defaultState = stateDefinition.any().setValue(FACING, Direction.NORTH);
        if (kind == Kind.BENCH) {
            defaultState = defaultState.setValue(CityBenchBlock.LEFT_CONNECTED, false)
                    .setValue(CityBenchBlock.RIGHT_CONNECTED, false);
        }
        registerDefaultState(defaultState);
    }

    public static CityPropBlock create(Kind kind) {
        BlockBehaviour.Properties properties = BlockBehaviour.Properties.of().strength(1.5F);
        return switch (kind) {
            case BENCH -> CityBenchBlock.create(properties.sound(SoundType.WOOD).noOcclusion());
            case TRASH_BIN -> new CityPropBlock(kind, properties.strength(2.0F, 3.0F).sound(SoundType.METAL).noOcclusion());
            case STREET_LAMP -> new CityPropBlock(kind, properties.strength(2.0F, 3.0F)
                    .sound(SoundType.METAL).noOcclusion().lightLevel(state -> 14));
            case BUS_STOP_SIGN, MAILBOX, FIRE_HYDRANT, PARKING_METER ->
                    new CityPropBlock(kind, properties.strength(2.0F, 3.0F).sound(SoundType.METAL).noOcclusion());
            case TRAFFIC_CONE -> new CityPropBlock(kind, properties.sound(SoundType.WOOL).noOcclusion());
        };
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction facing = context.getHorizontalDirection().getOpposite();
        BlockState placed = defaultBlockState().setValue(FACING, facing);
        if (kind == Kind.BENCH) {
            placed = placed.setValue(CityBenchBlock.LEFT_CONNECTED,
                            isMatchingBench(context.getLevel().getBlockState(
                                    context.getClickedPos().relative(facing.getCounterClockWise())), facing))
                    .setValue(CityBenchBlock.RIGHT_CONNECTED,
                            isMatchingBench(context.getLevel().getBlockState(
                                    context.getClickedPos().relative(facing.getClockWise())), facing));
        }
        return placed;
    }

    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState,
                                  LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        BlockState updated = super.updateShape(state, direction, neighborState, level, pos, neighborPos);
        if (kind != Kind.BENCH) return updated;
        Direction left = state.getValue(FACING).getCounterClockWise();
        Direction right = state.getValue(FACING).getClockWise();
        if (direction == left) {
            updated = updated.setValue(CityBenchBlock.LEFT_CONNECTED,
                    isMatchingBench(neighborState, state.getValue(FACING)));
        } else if (direction == right) {
            updated = updated.setValue(CityBenchBlock.RIGHT_CONNECTED,
                    isMatchingBench(neighborState, state.getValue(FACING)));
        }
        return updated;
    }

    private boolean isMatchingBench(BlockState other, Direction facing) {
        return other.getBlock() instanceof CityPropBlock bench && bench.kind == Kind.BENCH
                && other.hasProperty(FACING) && other.getValue(FACING) == facing;
    }

    private static VoxelShape benchShape(BlockState state) {
        VoxelShape shape = Shapes.or(Shapes.box(0.0D, .375D, .20D, 1.0D, .50D, .80D),
                Shapes.box(0.0D, .55D, .70D, 1.0D, .96D, .84D));
        boolean left = state.hasProperty(CityBenchBlock.LEFT_CONNECTED)
                && state.getValue(CityBenchBlock.LEFT_CONNECTED);
        boolean right = state.hasProperty(CityBenchBlock.RIGHT_CONNECTED)
                && state.getValue(CityBenchBlock.RIGHT_CONNECTED);
        if (!left) {
            shape = Shapes.or(shape, Shapes.box(.12D, 0, .24D, .25D, .40D, .36D),
                    Shapes.box(.12D, 0, .64D, .25D, .40D, .76D));
        }
        if (!right) {
            shape = Shapes.or(shape, Shapes.box(.75D, 0, .24D, .88D, .40D, .36D),
                    Shapes.box(.75D, 0, .64D, .88D, .40D, .76D));
        }
        if (left && right) {
            shape = Shapes.or(shape, Shapes.box(.44D, 0, .24D, .56D, .40D, .36D),
                    Shapes.box(.44D, 0, .64D, .56D, .40D, .76D));
        }
        return shape;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        VoxelShape shape = switch (kind) {
            case BENCH -> benchShape(state);
            case TRASH_BIN -> Shapes.box(.18D, 0, .18D, .82D, .94D, .82D);
            case STREET_LAMP -> Shapes.or(Shapes.box(.36D, 0, .36D, .64D, .78D, .64D),
                    Shapes.box(.18D, .70D, .18D, .82D, 1D, .82D));
            case BUS_STOP_SIGN -> Shapes.or(Shapes.box(.43D, 0, .43D, .57D, .80D, .57D),
                    Shapes.box(.12D, .48D, .34D, .88D, .96D, .66D));
            case TRAFFIC_CONE -> Shapes.or(Shapes.box(.18D, 0, .18D, .82D, .13D, .82D),
                    Shapes.box(.29D, .13D, .29D, .71D, .40D, .71D),
                    Shapes.box(.39D, .40D, .39D, .61D, .72D, .61D));
            case MAILBOX -> Shapes.or(Shapes.box(.43D, 0, .43D, .57D, .42D, .57D),
                    Shapes.box(.18D, .34D, .25D, .82D, .86D, .75D));
            case FIRE_HYDRANT -> Shapes.or(
                    Shapes.box(.24D,0,.24D,.76D,.18D,.76D),
                    Shapes.box(.34D,.18D,.34D,.66D,.78D,.66D),
                    Shapes.box(.28D,.70D,.28D,.72D,.92D,.72D),
                    Shapes.box(.25D,.42D,.08D,.75D,.60D,.35D),
                    Shapes.box(.25D,.42D,.65D,.75D,.60D,.92D));
            case PARKING_METER -> Shapes.or(
                    Shapes.box(.36D,0,.36D,.64D,.08D,.64D),
                    Shapes.box(.44D,.08D,.44D,.56D,.67D,.56D),
                    Shapes.box(.20D,.60D,.25D,.80D,.97D,.75D));
        };
        return rotateShape(shape, state.getValue(FACING));
    }

    private static VoxelShape rotateShape(VoxelShape shape, Direction facing) {
        if (facing == Direction.NORTH) return shape;
        VoxelShape[] result = {Shapes.empty()};
        shape.forAllBoxes((minX, minY, minZ, maxX, maxY, maxZ) -> {
            double fromX = minX, fromZ = minZ, toX = maxX, toZ = maxZ;
            switch (facing) {
                case EAST -> { fromX = minZ; toX = maxZ; fromZ = 1D - maxX; toZ = 1D - minX; }
                case SOUTH -> { fromX = 1D - maxX; toX = 1D - minX; fromZ = 1D - maxZ; toZ = 1D - minZ; }
                case WEST -> { fromX = 1D - maxZ; toX = 1D - minZ; fromZ = minX; toZ = maxX; }
                default -> { }
            }
            result[0] = Shapes.or(result[0], Shapes.box(fromX, minY, fromZ, toX, maxY, toZ));
        });
        return result[0];
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        if (kind == Kind.BENCH) {
            if (!level.isClientSide && player instanceof ServerPlayer serverPlayer && !serverPlayer.isPassenger()) {
                List<BenchSeatEntity> seats = level.getEntitiesOfClass(
                        BenchSeatEntity.class, new AABB(pos).inflate(0.25D, 0.2D, 0.25D));
                BenchSeatEntity occupied = seats.stream()
                        .filter(existing -> !existing.getPassengers().isEmpty()).findFirst().orElse(null);
                boolean occupiedByResident = !level.getEntitiesOfClass(
                        HumanNpcEntity.class, new AABB(pos).inflate(0.35D, 1.15D, 0.35D),
                        npc -> npc.isBenchRestingAt(pos)).isEmpty();
                if (occupied != null || occupiedByResident) {
                    player.displayClientMessage(Component.translatable("interaction.huhumn.bench_occupied"), true);
                } else {
                    BenchSeatEntity seat = seats.stream().findFirst().orElse(null);
                    if (seat == null) {
                        seat = new BenchSeatEntity(Huhumn.BENCH_SEAT.get(), level);
                        seat.setPos(pos.getX() + 0.5D, pos.getY() + 0.42D, pos.getZ() + 0.5D);
                        seat.setYRot(player.getYRot());
                        if (!level.addFreshEntity(seat)) return InteractionResult.sidedSuccess(false);
                    }
                    if (!serverPlayer.startRiding(seat, true)) seat.discard();
                }
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (kind == Kind.BUS_STOP_SIGN) {
            if (!level.isClientSide) {
                long time = Math.floorMod(level.getDayTime(), 24_000L);
                String key = time >= 16_000L ? "city.huhumn.bus_stop.night" : "city.huhumn.bus_stop.day";
                player.displayClientMessage(Component.translatable(key), false);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (kind == Kind.MAILBOX) {
            if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
                if (!player.getItemInHand(hand).isEmpty()) {
                    player.displayClientMessage(Component.translatable("city.huhumn.mailbox.empty_hand"), true);
                } else {
                    CareerManager.claimDailyNewspaper(serverPlayer, level.getDayTime());
                }
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (kind == Kind.PARKING_METER || kind == Kind.FIRE_HYDRANT) {
            if (!level.isClientSide) {
                String key = kind == Kind.PARKING_METER
                        ? "city.huhumn.parking_meter.info" : "city.huhumn.fire_hydrant.info";
                player.displayClientMessage(Component.translatable(key), true);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (kind != Kind.TRASH_BIN) return InteractionResult.PASS;
        ItemStack held = player.getItemInHand(hand);
        boolean recyclable = held.is(Huhumn.PAPER_CUP.get()) || held.is(Items.PAPER);
        if (!recyclable) {
            if (!level.isClientSide) player.displayClientMessage(
                    Component.translatable("block.huhumn.city_trash_bin.hint"), true);
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
            if (CareerManager.awardRecyclingCredit(serverPlayer, level.getDayTime()) > 0) held.shrink(1);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}