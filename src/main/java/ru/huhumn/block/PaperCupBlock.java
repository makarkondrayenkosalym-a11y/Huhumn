package ru.huhumn.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Small placeable empty takeaway cup, sized to sit naturally on desks and pavements. */
public final class PaperCupBlock extends Block {
    private static final VoxelShape SHAPE = Shapes.or(
            box(5, 1, 5, 11, 2, 11),
            box(5, 2, 5, 11, 7, 11),
            box(4, 7, 4, 12, 8, 12));

    public PaperCupBlock() {
        super(BlockBehaviour.Properties.of().strength(0.25F).sound(SoundType.WOOL).noOcclusion());
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }
}