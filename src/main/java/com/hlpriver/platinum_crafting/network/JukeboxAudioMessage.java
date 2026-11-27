package com.hlpriver.platinum_crafting.network;

import com.hlpriver.platinum_crafting.client.ClientRecordLoader;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * Server to client: a jukebox started playing a recorded platinum disc.
 *
 * <p>The server resolves the absolute path because the client cannot reliably
 * map a world-relative path to its save folder.</p>
 */
public class JukeboxAudioMessage {
    private final BlockPos pos;
    private final String path;
    private final String name;

    public JukeboxAudioMessage(BlockPos pos, String path, String name) {
        this.pos = pos;
        this.path = path == null ? "" : path;
        this.name = name == null ? "" : name;
    }

    public static void encode(JukeboxAudioMessage message, PacketBuffer buffer) {
        buffer.writeBlockPos(message.pos);
        buffer.writeString(message.path);
        buffer.writeString(message.name);
    }

    public static JukeboxAudioMessage decode(PacketBuffer buffer) {
        return new JukeboxAudioMessage(buffer.readBlockPos(), buffer.readString(), buffer.readString());
    }

    public static void handle(JukeboxAudioMessage message, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> ClientRecordLoader.handleJukeboxAudio(message)));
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
