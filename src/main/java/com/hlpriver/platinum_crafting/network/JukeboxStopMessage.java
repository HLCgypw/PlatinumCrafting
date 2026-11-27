package com.hlpriver.platinum_crafting.network;

import com.hlpriver.platinum_crafting.client.ClientRecordLoader;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.network.NetworkEvent;

import java.util.function.Supplier;

/** Server to client: the record at this jukebox was taken out (or it broke). */
public class JukeboxStopMessage {
    private final BlockPos pos;

    public JukeboxStopMessage(BlockPos pos) {
        this.pos = pos;
    }

    public static void encode(JukeboxStopMessage message, PacketBuffer buffer) {
        buffer.writeBlockPos(message.pos);
    }

    public static JukeboxStopMessage decode(PacketBuffer buffer) {
        return new JukeboxStopMessage(buffer.readBlockPos());
    }

    public static void handle(JukeboxStopMessage message, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> ClientRecordLoader.handleJukeboxStop(message)));
        context.setPacketHandled(true);
    }

    public BlockPos getPos() {
        return this.pos;
    }
}
