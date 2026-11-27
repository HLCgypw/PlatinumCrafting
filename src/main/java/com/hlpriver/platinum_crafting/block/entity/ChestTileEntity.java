package com.hlpriver.platinum_crafting.block.entity;

import com.hlpriver.platinum_crafting.container.CChestContainer;
import com.hlpriver.platinum_crafting.core.PlatinumCore;
import com.hlpriver.platinum_crafting.registry.MTileEntities;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.container.Container;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TranslationTextComponent;

/**
 * Block entity for {@code platinum_chest} (9 x 9 slots).
 */
public class ChestTileEntity extends AbstractPlatinumChestTileEntity {
    private static final int ROWS = 9;
    private static final int COLUMNS = 9;

    public ChestTileEntity() {
        super(MTileEntities.CHEST_TILE_ENTITY.get());
    }

    @Override
    protected ITextComponent getDefaultName() {
        return new TranslationTextComponent("container." + PlatinumCore.MOD_ID + ".chest");
    }

    @Override
    protected Container createMenu(int id, PlayerInventory player) {
        return new CChestContainer(id, player, this, ROWS);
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
