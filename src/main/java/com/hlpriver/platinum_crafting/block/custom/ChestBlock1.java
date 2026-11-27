package com.hlpriver.platinum_crafting.block.custom;

import com.hlpriver.platinum_crafting.block.entity.ChestTileEntity1;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.BlockState;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.IBlockReader;

import javax.annotation.Nullable;

/**
 * The 10 x 10 platinum chest. All chest behaviour lives in
 * {@link AbstractPlatinumChestBlock}; this class only supplies its block
 * entity.
 */
public class ChestBlock1 extends AbstractPlatinumChestBlock {

    public ChestBlock1(AbstractBlock.Properties properties) {
        super(properties);
    }

    @Nullable
    @Override
    public TileEntity createTileEntity(BlockState state, IBlockReader world) {
        return new ChestTileEntity1();
    }
}
