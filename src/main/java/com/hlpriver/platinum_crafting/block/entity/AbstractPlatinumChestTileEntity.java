package com.hlpriver.platinum_crafting.block.entity;

import com.hlpriver.platinum_crafting.block.custom.AbstractPlatinumChestBlock;
import net.minecraft.block.BlockState;
import net.minecraft.entity.item.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketBuffer;
import net.minecraft.tileentity.ITickableTileEntity;
import net.minecraft.tileentity.TileEntityType;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

/**
 * Shared behaviour for the two platinum chests.
 *
 * <p>The lid is driven by the block's {@code open} state. The server changes
 * that state when the first player opens / the last player closes the chest,
 * which is automatically synchronised to the client by vanilla. That keeps the
 * animation code on the client simple and avoids sending custom packets.</p>
 */
public abstract class AbstractPlatinumChestTileEntity extends BasicLootTileEntity implements ITickableTileEntity, IChestLidProvider {

    private int playerCount;
    private float lidAngle;
    private float prevLidAngle;

    protected AbstractPlatinumChestTileEntity(TileEntityType<?> typeIn) {
        super(typeIn);
    }

    /**
     * Number of rows the chest GUI uses. Also sent to the client when the
     * container is opened.
     */
    public abstract int getGuiRows();

    @Override
    public void openInventory(PlayerEntity player) {
        if (player.isSpectator() || this.world == null || this.world.isRemote) {
            return;
        }
        if (this.playerCount < 0) {
            this.playerCount = 0;
        }
        ++this.playerCount;
        if (this.playerCount == 1) {
            this.setOpen(true);
            this.playDoorSound(SoundEvents.BLOCK_CHEST_OPEN);
        }
    }

    @Override
    public void closeInventory(PlayerEntity player) {
        if (player.isSpectator() || this.world == null || this.world.isRemote) {
            return;
        }
        --this.playerCount;
        if (this.playerCount <= 0) {
            this.playerCount = 0;
            this.setOpen(false);
            this.playDoorSound(SoundEvents.BLOCK_CHEST_CLOSE);
        }
    }

    private void setOpen(boolean open) {
        World world = this.getWorld();
        if (world == null) {
            return;
        }
        BlockState state = this.getBlockState();
        if (state.getBlock() instanceof AbstractPlatinumChestBlock
                && state.get(AbstractPlatinumChestBlock.OPEN) != open) {
            world.setBlockState(this.getPos(), state.with(AbstractPlatinumChestBlock.OPEN, open), 3);
        }
    }

    private void playDoorSound(SoundEvent soundEvent) {
        World world = this.getWorld();
        if (world == null) {
            return;
        }
        double x = this.pos.getX() + 0.5D;
        double y = this.pos.getY() + 0.5D;
        double z = this.pos.getZ() + 0.5D;
        world.playSound(null, x, y, z, soundEvent, SoundCategory.BLOCKS, 0.5F,
                world.rand.nextFloat() * 0.1F + 0.9F);
    }

    @Override
    public void tick() {
        World world = this.getWorld();
        if (world == null) {
            return;
        }

        if (!world.isRemote) {
            // Safety net: if a container was never closed (for example after a
            // server restart), make sure the chest does not stay open forever.
            if (this.playerCount == 0 && this.getBlockState().get(AbstractPlatinumChestBlock.OPEN)) {
                this.setOpen(false);
            }
            return;
        }

        this.prevLidAngle = this.lidAngle;

        BlockState state = this.getBlockState();
        boolean open = state.getBlock() instanceof AbstractPlatinumChestBlock
                && state.get(AbstractPlatinumChestBlock.OPEN);
        float target = open ? 1.0F : 0.0F;
        if (this.lidAngle < target) {
            this.lidAngle = Math.min(target, this.lidAngle + 0.1F);
        } else if (this.lidAngle > target) {
            this.lidAngle = Math.max(target, this.lidAngle - 0.1F);
        }
    }

    @Override
    public float getLidAngle(float partialTicks) {
        return MathHelper.lerp(partialTicks, this.prevLidAngle, this.lidAngle);
    }

    @Override
    public void writeScreenOpeningData(ServerPlayerEntity serverPlayerEntity, PacketBuffer packetBuffer) {
        packetBuffer.writeInt(this.getGuiRows());
        packetBuffer.writeBlockPos(this.getPos());
    }

    /**
     * Drops every stack stored in this chest. Called from the block's
     * {@code onReplaced} so that breaking a chest does not delete its contents.
     */
    public void dropItems(World world, BlockPos pos) {
        if (this.isEmpty()) {
            return;
        }
        for (int i = 0; i < this.getSizeInventory(); ++i) {
            ItemStack stack = this.getStackInSlot(i);
            if (stack.isEmpty()) {
                continue;
            }
            float offsetX = world.rand.nextFloat() * 0.8F + 0.1F;
            float offsetY = world.rand.nextFloat() * 0.8F + 0.1F;
            float offsetZ = world.rand.nextFloat() * 0.8F + 0.1F;
            ItemEntity itemEntity = new ItemEntity(world,
                    pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, stack);
            itemEntity.setMotion((offsetX - 0.5D) * 0.2D,
                    (offsetY - 0.5D) * 0.2D, (offsetZ - 0.5D) * 0.2D);
            world.addEntity(itemEntity);
        }
    }
}
