package com.hlpriver.platinum_crafting.block.custom;

import com.hlpriver.platinum_crafting.block.entity.RecordLoaderTileEntity;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.inventory.InventoryHelper;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.World;
import net.minecraftforge.fml.network.NetworkHooks;

import javax.annotation.Nullable;

/**
 * The platinum record loader.
 *
 * <p>A plain full block that owns a {@link RecordLoaderTileEntity}; using it
 * opens the recording GUI. Its texture is the existing
 * {@code platinum_chest.png} block texture, as requested.</p>
 */
public class RecordLoaderBlock extends Block {

    public RecordLoaderBlock(AbstractBlock.Properties properties) {
        super(properties);
    }

    @Override
    public boolean hasTileEntity(BlockState state) {
        return true;
    }

    @Nullable
    @Override
    public TileEntity createTileEntity(BlockState state, IBlockReader world) {
        return new RecordLoaderTileEntity();
    }

    @Override
    public ActionResultType onBlockActivated(BlockState state, World worldIn, BlockPos pos,
                                             PlayerEntity player, Hand handIn, BlockRayTraceResult hit) {
        if (!worldIn.isRemote) {
            TileEntity tileEntity = worldIn.getTileEntity(pos);
            if (tileEntity instanceof RecordLoaderTileEntity) {
                // The block entity is the INamedContainerProvider and also
                // writes the block position the client needs to find it again.
                NetworkHooks.openGui((ServerPlayerEntity) player,
                        (RecordLoaderTileEntity) tileEntity, pos);
            }
        }
        return ActionResultType.SUCCESS;
    }

    @Override
    public void onReplaced(BlockState state, World worldIn, BlockPos pos,
                           BlockState newState, boolean isMoving) {
        if (state.getBlock() != newState.getBlock()) {
            TileEntity tileEntity = worldIn.getTileEntity(pos);
            if (tileEntity instanceof RecordLoaderTileEntity) {
                InventoryHelper.dropInventoryItems(worldIn, pos, (RecordLoaderTileEntity) tileEntity);
                worldIn.updateComparatorOutputLevel(pos, this);
            }
            super.onReplaced(state, worldIn, pos, newState, isMoving);
        }
    }
}
