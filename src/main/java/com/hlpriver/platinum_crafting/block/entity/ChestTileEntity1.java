package com.hlpriver.platinum_crafting.block.entity;

import com.hlpriver.platinum_crafting.container.CChestContainer1;
import com.hlpriver.platinum_crafting.core.PlatinumCore;
import com.hlpriver.platinum_crafting.registry.MTileEntities;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.container.Container;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TranslationTextComponent;

/**
 * Block entity for {@code platinum_chest_1} (10 x 10 slots).
 */
public class ChestTileEntity1 extends AbstractPlatinumChestTileEntity {
    private static final int ROWS = 10;
    private static final int COLUMNS = 10;

    public ChestTileEntity1() {
        super(MTileEntities.CHEST_TILE_ENTITY_1.get());
    }

    @Override
    protected ITextComponent getDefaultName() {
        return new TranslationTextComponent("container." + PlatinumCore.MOD_ID + ".chest_1");
    }

    @Override
    protected Container createMenu(int id, PlayerInventory player) {
        return new CChestContainer1(id, player, this);
    }

    @Override
    public int getSizeInventory() {
        return ROWS * COLUMNS;
    }

    @Override
    public int getGuiRows() {
        return ROWS;
    }
}
