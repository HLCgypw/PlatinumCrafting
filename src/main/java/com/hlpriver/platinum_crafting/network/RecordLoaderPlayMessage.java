package com.hlpriver.platinum_crafting.network;

import com.hlpriver.platinum_crafting.client.ClientRecordLoader;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * Server to client: "play this ogg file now" (the preview button).
 *
 * <p>The server resolves the absolute path, so the client never has to guess
 * where the world save is.</p>
 */
public class RecordLoaderPlayMessage {
    private final BlockPos pos;
    private final String path;
    private final String name;

    public RecordLoaderPlayMessage(BlockPos pos, String path, String name) {
        this.pos = pos;
        this.path = path == null ? "" : path;
        this.name = name == null ? "" : name;
    }

    public static void encode(RecordLoaderPlayMessage message, PacketBuffer buffer) {
        buffer.writeBlockPos(message.pos);
        buffer.writeString(message.path);
        buffer.writeString(message.name);
    }

    public static RecordLoaderPlayMessage decode(PacketBuffer buffer) {
        return new RecordLoaderPlayMessage(buffer.readBlockPos(), buffer.readString(), buffer.readString());
    }

    public static void handle(RecordLoaderPlayMessage message, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> ClientRecordLoader.handlePlay(message)));
        context.setPacketHandled(true);
    }

    public BlockPos getPos() {
        return this.pos;
    }

    public String getPath() {
        return this.path;
    }

    public String getName() {
        return this.name;
    }
}
