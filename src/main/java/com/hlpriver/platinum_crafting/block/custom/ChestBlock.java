package com.hlpriver.platinum_crafting.block.custom;

import com.hlpriver.platinum_crafting.block.entity.ChestTileEntity;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.BlockState;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.IBlockReader;

import javax.annotation.Nullable;

/**
 * The 9 x 9 platinum chest. All chest behaviour lives in
 * {@link AbstractPlatinumChestBlock}; this class only supplies its block
 * entity.
 */
public class ChestBlock extends AbstractPlatinumChestBlock {

    public ChestBlock(AbstractBlock.Properties properties) {
        super(properties);
    }

    @Nullable
    @Override
    public TileEntity createTileEntity(BlockState state, IBlockReader world) {
        return new ChestTileEntity();
    }
}
