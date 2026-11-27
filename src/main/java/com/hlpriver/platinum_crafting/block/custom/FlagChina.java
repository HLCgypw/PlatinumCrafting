package com.hlpriver.platinum_crafting.block.custom;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.HorizontalBlock;
import net.minecraft.item.BlockItemUseContext;
import net.minecraft.state.StateContainer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.shapes.ISelectionContext;
import net.minecraft.util.math.shapes.VoxelShape;
import net.minecraft.world.IBlockReader;

import javax.annotation.Nullable;

public class FlagChina extends HorizontalBlock {
    public FlagChina(Properties builder) {
        super(builder);
    }
    //NS
    private static final VoxelShape SHAPE_N = java.util.Optional.of(
            Block.makeCuboidShape(7, 0, -16, 7+2, 30, -16+45)).get();
    private static final VoxelShape SHAPE_S = java.util.Optional.of(
            Block.makeCuboidShape(7, 0, 32-45, 7+2, 30, 32)).get();
    //EW
    private static final VoxelShape SHAPE_W = java.util.Optional.of(
            Block.makeCuboidShape(-16, 0, 7, -16+45, 30, 7+2)).get();
    private static final VoxelShape SHAPE_E = java.util.Optional.of(
            Block.makeCuboidShape(32-45, 0, 7, 32, 30, 7+2)).get();

    @Override
    public VoxelShape getShape(BlockState blockState, IBlockReader blockReader, BlockPos blockPos, ISelectionContext selectionContext) {
        switch (blockState.get(HORIZONTAL_FACING)){
            case WEST:
                return SHAPE_W;
            case SOUTH:
                return SHAPE_S;
            case EAST:
                return SHAPE_E;
            case NORTH:
            default:
                return SHAPE_N;
        }
    }

    @Override
    protected void fillStateContainer(StateContainer.Builder<Block, BlockState> builder) {
        builder.add(HORIZONTAL_FACING);
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockItemUseContext context) {
        return this.getDefaultState().with(HORIZONTAL_FACING,context.getPlacementHorizontalFacing().getOpposite());
    }
}
