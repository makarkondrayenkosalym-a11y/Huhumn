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
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import ru.huhumn.Huhumn;
import ru.huhumn.career.CareerManager;

/** Vanilla-scale city furniture. The bin and bus stop sign have small, useful interactions. */
public final class CityPropBlock extends Block {
    public enum Kind { BENCH, TRASH_BIN, STREET_LAMP, BUS_STOP_SIGN, TRAFFIC_CONE, MAILBOX }
    private static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    private final Kind kind;

    private CityPropBlock(Kind kind, Properties properties) {
        super(properties);
        this.kind = kind;
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    public static CityPropBlock create(Kind kind) {
        BlockBehaviour.Properties properties = BlockBehaviour.Properties.of().strength(1.5F);
        return switch (kind) {
            case BENCH -> new CityPropBlock(kind, properties.sound(SoundType.WOOD).noOcclusion());
            case TRASH_BIN -> new CityPropBlock(kind, properties.strength(2.0F,3.0F).sound(SoundType.METAL).noOcclusion());
            case STREET_LAMP -> new CityPropBlock(kind, properties.strength(2.0F,3.0F)
                    .sound(SoundType.METAL).noOcclusion().lightLevel(state -> 14));
            case BUS_STOP_SIGN, MAILBOX -> new CityPropBlock(kind, properties.sound(SoundType.METAL).noOcclusion());
            case TRAFFIC_CONE -> new CityPropBlock(kind, properties.sound(SoundType.WOOL).noOcclusion());
        };
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> builder) { builder.add(FACING); }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        VoxelShape shape = switch (kind) {
            case BENCH -> Shapes.or(Shapes.box(.06D,.38D,.20D,.94D,.54D,.80D),
                    Shapes.box(.06D,.55D,.70D,.94D,.96D,.84D),
                    Shapes.box(.12D,0,.24D,.25D,.40D,.36D),Shapes.box(.75D,0,.24D,.88D,.40D,.36D),
                    Shapes.box(.12D,0,.64D,.25D,.40D,.76D),Shapes.box(.75D,0,.64D,.88D,.40D,.76D));
            case TRASH_BIN -> Shapes.box(.18D,0,.18D,.82D,.94D,.82D);
            case STREET_LAMP -> Shapes.or(Shapes.box(.36D,0,.36D,.64D,.78D,.64D),
                    Shapes.box(.18D,.70D,.18D,.82D,1D,.82D));
            case BUS_STOP_SIGN -> Shapes.or(Shapes.box(.43D,0,.43D,.57D,.80D,.57D),
                    Shapes.box(.12D,.48D,.34D,.88D,.96D,.66D));
            case TRAFFIC_CONE -> Shapes.or(Shapes.box(.18D,0,.18D,.82D,.13D,.82D),
                    Shapes.box(.29D,.13D,.29D,.71D,.40D,.71D),Shapes.box(.39D,.40D,.39D,.61D,.72D,.61D));
            case MAILBOX -> Shapes.or(Shapes.box(.43D,0,.43D,.57D,.42D,.57D),
                    Shapes.box(.18D,.34D,.25D,.82D,.86D,.75D));
        };
        return rotateShape(shape,state.getValue(FACING));
    }

    private static VoxelShape rotateShape(VoxelShape shape,Direction facing) {
        if(facing==Direction.NORTH) return shape;
        VoxelShape[] result={Shapes.empty()};
        shape.forAllBoxes((minX,minY,minZ,maxX,maxY,maxZ)->{
            double fromX=minX,fromZ=minZ,toX=maxX,toZ=maxZ;
            switch(facing) {
                case EAST -> {fromX=minZ;toX=maxZ;fromZ=1D-maxX;toZ=1D-minX;}
                case SOUTH -> {fromX=1D-maxX;toX=1D-minX;fromZ=1D-maxZ;toZ=1D-minZ;}
                case WEST -> {fromX=1D-maxZ;toX=1D-minZ;fromZ=minX;toZ=maxX;}
                default -> { }
            }
            result[0]=Shapes.or(result[0],Shapes.box(fromX,minY,fromZ,toX,maxY,toZ));
        });
        return result[0];
    }

    @Override
    public InteractionResult use(BlockState state,Level level,BlockPos pos,Player player,
                                 InteractionHand hand,BlockHitResult hit) {
        if(kind==Kind.BUS_STOP_SIGN) {
            if(!level.isClientSide) {
                long time=Math.floorMod(level.getDayTime(),24_000L);
                String key=time>=16_000L?"city.huhumn.bus_stop.night":"city.huhumn.bus_stop.day";
                player.displayClientMessage(Component.translatable(key),false);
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
        if(kind!=Kind.TRASH_BIN) return InteractionResult.PASS;        if(kind!=Kind.TRASH_BIN) return InteractionResult.PASS;
        ItemStack held=player.getItemInHand(hand);
        boolean recyclable=held.is(Huhumn.PAPER_CUP.get())||held.is(Items.PAPER);
        if(!recyclable) {
            if(!level.isClientSide) player.displayClientMessage(
                    Component.translatable("block.huhumn.city_trash_bin.hint"),true);
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if(!level.isClientSide&&player instanceof ServerPlayer serverPlayer) {
            if(CareerManager.awardRecyclingCredit(serverPlayer,level.getDayTime())>0) held.shrink(1);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
