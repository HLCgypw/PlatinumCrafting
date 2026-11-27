package com.hlpriver.platinum_crafting.container;

import com.hlpriver.platinum_crafting.block.entity.RecordLoaderTileEntity;
import com.hlpriver.platinum_crafting.registry.MContainers;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.container.Container;
import net.minecraft.inventory.container.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketBuffer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;

/**
 * Container of the platinum record loader.
 *
 * <p>Two machine slots (input disc on the left, finished disc on the right) and
 * the standard 9 x 4 player inventory, positioned exactly where the
 * {@code recordloader.png} GUI draws its frames.</p>
 */
public class RecordLoaderContainer extends Container {
    private static final int TE_SLOT_COUNT = RecordLoaderTileEntity.INVENTORY_SIZE;
    private static final int PLAYER_INVENTORY_START = TE_SLOT_COUNT;

    /** Slot positions taken from the GUI texture. */
    private static final int INPUT_SLOT_X = 116;
    private static final int INPUT_SLOT_Y = 47;
    private static final int OUTPUT_SLOT_X = 158;
    private static final int OUTPUT_SLOT_Y = 47;
    private static final int PLAYER_SLOTS_X = 42;
    private static final int PLAYER_SLOTS_Y = 84;
    private static final int HOTBAR_Y = 142;

    private final IInventory inventory;
    private final RecordLoaderTileEntity tileEntity;

    /** Server side constructor: the block entity is known. */
    public RecordLoaderContainer(int id, PlayerInventory playerInventory, RecordLoaderTileEntity tileEntity) {
        super(MContainers.RECORD_LOADER.get(), id);
        this.tileEntity = tileEntity;
        this.inventory = tileEntity;
        this.addSlots(playerInventory);
    }

    /** Client side constructor: the block entity is looked up from the buffer. */
    public RecordLoaderContainer(int id, PlayerInventory playerInventory, PacketBuffer buffer) {
        super(MContainers.RECORD_LOADER.get(), id);
        BlockPos pos = buffer.readBlockPos();
        TileEntity found = playerInventory.player.world == null
                ? null
                : playerInventory.player.world.getTileEntity(pos);
        this.tileEntity = found instanceof RecordLoaderTileEntity
                ? (RecordLoaderTileEntity) found
                : null;
        this.inventory = this.tileEntity != null ? this.tileEntity : new Inventory(TE_SLOT_COUNT);
        this.addSlots(playerInventory);
    }

    private void addSlots(PlayerInventory playerInventory) {
        this.addSlot(new Slot(this.inventory, RecordLoaderTileEntity.SLOT_INPUT,
                INPUT_SLOT_X, INPUT_SLOT_Y) {
            @Override
            public boolean isItemValid(ItemStack stack) {
                return RecordLoaderTileEntity.acceptsInput(stack);
            }

            @Override
            public int getSlotStackLimit() {
                return 1;
            }
        });

        this.addSlot(new Slot(this.inventory, RecordLoaderTileEntity.SLOT_OUTPUT,
                OUTPUT_SLOT_X, OUTPUT_SLOT_Y) {
            @Override
            public boolean isItemValid(ItemStack stack) {
                // The output slot is filled by the machine only.
                return false;
            }

            @Override
            public int getSlotStackLimit() {
                return 1;
            }

            @Override
            public boolean canTakeStack(PlayerEntity player) {
                return tileEntity == null || !tileEntity.isRecording();
            }
        });

        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                int index = column + row * 9 + 9;
                int x = PLAYER_SLOTS_X + column * 18;
                int y = PLAYER_SLOTS_Y + row * 18;
                this.addSlot(new Slot(playerInventory, index, x, y));
            }
        }
        for (int column = 0; column < 9; column++) {
            int x = PLAYER_SLOTS_X + column * 18;
            this.addSlot(new Slot(playerInventory, column, x, HOTBAR_Y));
        }
    }

    @Override
    public boolean canInteractWith(PlayerEntity player) {
        return this.inventory.isUsableByPlayer(player);
    }

    @Override
    public void onContainerClosed(PlayerEntity player) {
        super.onContainerClosed(player);
        if (!player.world.isRemote && this.tileEntity != null && player instanceof ServerPlayerEntity) {
            this.tileEntity.removeViewer((ServerPlayerEntity) player);
        }
    }

    @Override
    public ItemStack transferStackInSlot(PlayerEntity player, int index) {
        ItemStack result = ItemStack.EMPTY;
        Slot slot = this.inventorySlots.get(index);
        if (slot == null || !slot.getHasStack()) {
            return ItemStack.EMPTY;
        }

        ItemStack stack = slot.getStack();
        result = stack.copy();
        if (index < TE_SLOT_COUNT) {
            if (!this.mergeItemStack(stack, PLAYER_INVENTORY_START, this.inventorySlots.size(), true)) {
                return ItemStack.EMPTY;
            }
        } else {
            if (!RecordLoaderTileEntity.acceptsInput(stack)) {
                return ItemStack.EMPTY;
            }
            if (!this.mergeItemStack(stack, RecordLoaderTileEntity.SLOT_INPUT,
                    RecordLoaderTileEntity.SLOT_OUTPUT, false)) {
                return ItemStack.EMPTY;
            }
        }

        if (stack.isEmpty()) {
            slot.putStack(ItemStack.EMPTY);
        } else {
            slot.onSlotChanged();
        }
        if (stack.getCount() == result.getCount()) {
            return ItemStack.EMPTY;
        }
        slot.onTake(player, stack);
        return result;
    }

    /** Client GUI accessor; may be {@code null} in the rare case the block entity is missing. */
    public RecordLoaderTileEntity getTileEntity() {
        return this.tileEntity;
    }

    public IInventory getLoaderInventory() {
        return this.inventory;
    }
}
