package com.hlpriver.platinum_crafting.block.custom;

import com.hlpriver.platinum_crafting.block.entity.AbstractPlatinumChestTileEntity;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.HorizontalBlock;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.inventory.container.INamedContainerProvider;
import net.minecraft.item.BlockItemUseContext;
import net.minecraft.state.BooleanProperty;
import net.minecraft.state.DirectionProperty;
import net.minecraft.state.StateContainer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.Hand;
import net.minecraft.util.Mirror;
import net.minecraft.util.Rotation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.shapes.ISelectionContext;
import net.minecraft.util.math.shapes.VoxelShape;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.World;
import net.minecraftforge.fml.network.NetworkHooks;

import javax.annotation.Nullable;

/**
 * Common block implementation for both platinum chests.
 *
 * <p>The actual chest model is drawn by {@code PlatinumChestRenderer}; the
 * block itself only provides a particle texture (see the block model JSON).
 * This is exactly how vanilla chests work: their block model is empty and the
 * visible geometry comes from the block entity renderer.</p>
 */
public abstract class AbstractPlatinumChestBlock extends Block {
    public static final DirectionProperty FACING = HorizontalBlock.HORIZONTAL_FACING;
    public static final BooleanProperty OPEN = BooleanProperty.create("open");

    /**
     * Slightly smaller than a full block, matching the vanilla chest hitbox.
     * The renderer draws a 14 x 14 x 14 chest inside this space.
     */
    private static final VoxelShape SHAPE = Block.makeCuboidShape(1.0D, 0.0D, 1.0D, 15.0D, 14.0D, 15.0D);

    protected AbstractPlatinumChestBlock(AbstractBlock.Properties properties) {
        super(properties);
        this.setDefaultState(this.getStateContainer().getBaseState()
                .with(FACING, net.minecraft.util.Direction.NORTH)
                .with(OPEN, false));
    }

    @Override
    public boolean hasTileEntity(BlockState state) {
        return true;
    }

    @Nullable
    @Override
    public abstract TileEntity createTileEntity(BlockState state, IBlockReader world);

    @Override
    public BlockState getStateForPlacement(BlockItemUseContext context) {
        // The front of the chest should face the player who placed it.
        return this.getDefaultState().with(FACING, context.getPlacementHorizontalFacing().getOpposite());
    }

    @Override
    protected void fillStateContainer(StateContainer.Builder<Block, BlockState> builder) {
        super.fillStateContainer(builder);
        builder.add(FACING, OPEN);
    }

    @Override
    public VoxelShape getShape(BlockState state, IBlockReader worldIn, BlockPos pos, ISelectionContext context) {
        return SHAPE;
    }

    @Override
    public ActionResultType onBlockActivated(BlockState state, World worldIn, BlockPos pos,
                                             PlayerEntity player, Hand handIn, BlockRayTraceResult hit) {
        if (!worldIn.isRemote) {
            TileEntity tileEntity = worldIn.getTileEntity(pos);
            if (tileEntity instanceof AbstractPlatinumChestTileEntity) {
                AbstractPlatinumChestTileEntity chest = (AbstractPlatinumChestTileEntity) tileEntity;
                // The chest block entity is the INamedContainerProvider; the
                // extra data tells the client which GUI size and position to use.
                NetworkHooks.openGui((ServerPlayerEntity) player,
                        (INamedContainerProvider) chest, buf -> {
                            buf.writeInt(chest.getGuiRows());
                            buf.writeBlockPos(pos);
                        });
            }
        }
        return ActionResultType.SUCCESS;
    }

    @Override
    public void onReplaced(BlockState state, World worldIn, BlockPos pos,
                           BlockState newState, boolean isMoving) {
        if (state.getBlock() != newState.getBlock()) {
            TileEntity tileEntity = worldIn.getTileEntity(pos);
            if (tileEntity instanceof AbstractPlatinumChestTileEntity) {
                ((AbstractPlatinumChestTileEntity) tileEntity).dropItems(worldIn, pos);
                worldIn.removeTileEntity(pos);
            }
        }
        super.onReplaced(state, worldIn, pos, newState, isMoving);
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return state.with(FACING, rotation.rotate(state.get(FACING)));
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.toRotation(state.get(FACING)));
    }
}
