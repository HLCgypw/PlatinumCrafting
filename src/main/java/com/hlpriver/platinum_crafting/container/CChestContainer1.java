package com.hlpriver.platinum_crafting.container;

import com.hlpriver.platinum_crafting.registry.MContainers;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.container.Container;
import net.minecraft.inventory.container.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketBuffer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;

public class CChestContainer1 extends Container {
    private static final int ROWS = 10;
    private static final int COLUMNS = 10;
    private static final int SLOT_COUNT = ROWS * COLUMNS;
    private final IInventory chestInventory;

    public CChestContainer1(int id, PlayerInventory playerInventory, IInventory chestInventory) {
        super(MContainers.CHEST_10X10_CONTAINER.get(), id);
        this.chestInventory = chestInventory;
        // Opens the lid on the server; the client learns the new open state
        // through the normal block state synchronisation.
        chestInventory.openInventory(playerInventory.player);
        addSlots(chestInventory, playerInventory);
    }

    public CChestContainer1(int id, PlayerInventory playerInventory, PacketBuffer buffer) {
        super(MContainers.CHEST_10X10_CONTAINER.get(), id);
        // Keep the opening-data layout identical to the other chest container:
        // GUI rows first, then the block position.
        buffer.readInt();
        BlockPos pos = buffer.readBlockPos();
        IInventory inv;
        TileEntity te = playerInventory.player.world.getTileEntity(pos);
        if (te instanceof IInventory) {
            inv = (IInventory) te;
        } else {
            inv = new Inventory(SLOT_COUNT);
        }
        this.chestInventory = inv;
        addSlots(inv, playerInventory);
    }

    private void addSlots(IInventory chestInv, PlayerInventory playerInv) {
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLUMNS; col++) {
                int index = col + row * COLUMNS;
                int x = 8 + col * 18;
                int y = 18 + row * 18;
                addSlot(new Slot(chestInv, index, x, y));
            }
        }
        int startY = 212;
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                int index = col + row * 9 + 9;
                int x = 17 + col * 18;
                int y = startY + row * 18;
                addSlot(new Slot(playerInv, index, x, y));
            }
        }
        for (int col = 0; col < 9; col++) {
            int x = 17 + col * 18;
            int y = startY + 57;
            addSlot(new Slot(playerInv, col, x, y));
        }
    }

    @Override
    public boolean canInteractWith(PlayerEntity player) {
        return chestInventory.isUsableByPlayer(player);
    }

    @Override
    public void onContainerClosed(PlayerEntity player) {
        super.onContainerClosed(player);
        this.chestInventory.closeInventory(player);
    }

    @Override
    public ItemStack transferStackInSlot(PlayerEntity player, int index) {
        ItemStack result = ItemStack.EMPTY;
        Slot slot = inventorySlots.get(index);
        if (slot != null && slot.getHasStack()) {
            ItemStack stack = slot.getStack();
            result = stack.copy();
            if (index < SLOT_COUNT) {
                if (!mergeItemStack(stack, SLOT_COUNT, inventorySlots.size(), false)) {
                    return ItemStack.EMPTY;
                }
            } else {
                if (!mergeItemStack(stack, 0, SLOT_COUNT, false)) {
                    return ItemStack.EMPTY;
                }
            }
            if (stack.isEmpty()) {
                slot.putStack(ItemStack.EMPTY);
            } else {
                slot.onSlotChanged();
            }
        }
        return result;
    }

    public IInventory getChestInventory() {
        return chestInventory;
    }

    public int getRows() {
        return ROWS;
    }

    public int getColumns() {
        return COLUMNS;
    }
}