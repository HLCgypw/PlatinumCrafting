package com.hlpriver.platinum_crafting.network;

import com.hlpriver.platinum_crafting.block.entity.RecordLoaderTileEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.network.PacketBuffer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.fml.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * Client to server: "the player pressed a button in the record loader GUI".
 *
 * <p>The path is only sent for {@link #ACTION_SET_FILE}; the server validates
 * it again (extension, existence and Ogg header) before using it.</p>
 */
public class RecordLoaderActionMessage {
    public static final int ACTION_HELLO = 0;
    public static final int ACTION_SET_FILE = 1;
    public static final int ACTION_VERIFY = 2;
    public static final int ACTION_START = 3;
    public static final int ACTION_PLAY = 4;

    private final BlockPos pos;
    private final int action;
    private final String path;

    public RecordLoaderActionMessage(BlockPos pos, int action) {
        this(pos, action, "");
    }

    public RecordLoaderActionMessage(BlockPos pos, int action, String path) {
        this.pos = pos;
        this.action = action;
        this.path = path == null ? "" : path;
    }

    public static void encode(RecordLoaderActionMessage message, PacketBuffer buffer) {
        buffer.writeBlockPos(message.pos);
        buffer.writeInt(message.action);
        buffer.writeString(message.path);
    }

    public static RecordLoaderActionMessage decode(PacketBuffer buffer) {
        return new RecordLoaderActionMessage(buffer.readBlockPos(), buffer.readInt(), buffer.readString());
    }

    public static void handle(RecordLoaderActionMessage message, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            ServerPlayerEntity player = context.getSender();
            if (player == null || player.world == null) {
                return;
            }
            TileEntity tileEntity = player.world.getTileEntity(message.pos);
            if (tileEntity instanceof RecordLoaderTileEntity) {
                ((RecordLoaderTileEntity) tileEntity).handleAction(player, message.action, message.path);
            }
        });
        context.setPacketHandled(true);
    }
}
