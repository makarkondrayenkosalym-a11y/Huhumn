package ru.huhumn.block;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/** Bench state properties select end, middle and joinable seat models. */
public final class CityBenchBlock extends CityPropBlock {
    public static final BooleanProperty LEFT_CONNECTED = BooleanProperty.create("left");
    public static final BooleanProperty RIGHT_CONNECTED = BooleanProperty.create("right");

    private CityBenchBlock(Properties properties) {
        super(Kind.BENCH, properties);
    }

    static CityBenchBlock create(Properties properties) {
        return new CityBenchBlock(properties);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, LEFT_CONNECTED, RIGHT_CONNECTED);
    }
}