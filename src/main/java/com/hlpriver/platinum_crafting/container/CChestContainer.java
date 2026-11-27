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

public class CChestContainer extends Container {
    private final IInventory Cinventory;
    private final int ChestNumRows;
    private final int NUM_ROWS = 9;

    public CChestContainer(int id, PlayerInventory playerInventory, IInventory CinventoryA, int NumRows) {
        super(MContainers.CHEST_9X9_CONTAINER.get(), id);
        this.Cinventory = CinventoryA;
        this.ChestNumRows = NumRows;
        // Vanilla calls this from ChestContainer's constructor; it tells the
        // chest to open its lid (server side only).
        CinventoryA.openInventory(playerInventory.player);
        addSlots(CinventoryA, playerInventory);
    }

    public CChestContainer(int id, PlayerInventory playerInventory, PacketBuffer buffer) {
        super(MContainers.CHEST_9X9_CONTAINER.get(), id);
        int rows = buffer.readInt();
        BlockPos pos = buffer.readBlockPos();
        IInventory chestInv;
        TileEntity te = playerInventory.player.world.getTileEntity(pos);
        if (te instanceof IInventory) {
            chestInv = (IInventory) te;
        } else {
            chestInv = new Inventory(rows * NUM_ROWS);
        }
        this.ChestNumRows = rows;
        this.Cinventory = chestInv;
        addSlots(chestInv, playerInventory);
    }

    public void addSlots(IInventory cinventoryA, PlayerInventory playerInventory) {
        for (int row = 0; row < ChestNumRows; row++) {
            for (int col = 0; col < NUM_ROWS; col++) {
                int index = col + row * NUM_ROWS;
                int x = 8 + col * 18;
                int y = 18 + row * 18;
                addSlot(new Slot(cinventoryA, index, x, y));
            }
        }
        int StartY = 194;
        for (int row1 = 0; row1 < 3; row1++) {
            for (int col1 = 0; col1 < 9; col1++) {
                int index = col1 + row1 * 9 + 9;
                int x = 8 + col1 * 18;
                int y = StartY + row1 * 18;
                addSlot(new Slot(playerInventory, index, x, y));
            }
        }
        for (int col2 = 0; col2 < 9; col2++) {
            int x = 8 + col2 * 18;
            int y = StartY + 57;
            addSlot(new Slot(playerInventory, col2, x, y));
        }
    }

    @Override
    public boolean canInteractWith(PlayerEntity player) {
        return Cinventory.isUsableByPlayer(player);
    }

    @Override
    public void onContainerClosed(PlayerEntity playerIn) {
        super.onContainerClosed(playerIn);
        this.Cinventory.closeInventory(playerIn);
    }

    @Override
    public ItemStack transferStackInSlot(PlayerEntity playerIn, int index) {
        ItemStack result = ItemStack.EMPTY;
        Slot slot = inventorySlots.get(index);
        if (slot != null && slot.getHasStack()) {
            ItemStack stack = slot.getStack();
            result = stack.copy();
            int chestSlots = ChestNumRows * NUM_ROWS;
            if (index < chestSlots) {
                if (!mergeItemStack(stack, chestSlots, inventorySlots.size(), true)) {
                    return ItemStack.EMPTY;
                }
            } else if (!mergeItemStack(stack, 0, chestSlots, false)) {
                return ItemStack.EMPTY;
            }
            if (stack.isEmpty()) {
                slot.putStack(ItemStack.EMPTY);
            } else {
                slot.onSlotChanged();
            }
        }
        return result;
    }
}