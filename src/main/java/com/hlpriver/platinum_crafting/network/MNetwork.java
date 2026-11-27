package com.hlpriver.platinum_crafting.network;

import com.hlpriver.platinum_crafting.core.PlatinumCore;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.network.NetworkRegistry;
import net.minecraftforge.fml.network.simple.SimpleChannel;

/**
 * Network channel of the mod.
 *
 * <p>Three messages are enough for the record loader: the client asks for an
 * action, the server pushes state, the server tells the client which file to
 * play.</p>
 */
public final class MNetwork {
    /** Bump whenever the packet layout changes. */
    private static final String PROTOCOL_VERSION = "2";

    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(PlatinumCore.MOD_ID, "record_loader"),
            () -> PROTOCOL_VERSION,
            PROTOCOL_VERSION::equals,
            PROTOCOL_VERSION::equals);

    private MNetwork() {
    }

    /** Called once from the mod constructor, on both sides. */
    public static void register() {
        int id = 0;
        CHANNEL.registerMessage(id++, RecordLoaderActionMessage.class,
                RecordLoaderActionMessage::encode,
                RecordLoaderActionMessage::decode,
                RecordLoaderActionMessage::handle);
        CHANNEL.registerMessage(id++, RecordLoaderSyncMessage.class,
                RecordLoaderSyncMessage::encode,
                RecordLoaderSyncMessage::decode,
                RecordLoaderSyncMessage::handle);
        CHANNEL.registerMessage(id++, RecordLoaderPlayMessage.class,
                RecordLoaderPlayMessage::encode,
                RecordLoaderPlayMessage::decode,
                RecordLoaderPlayMessage::handle);
        CHANNEL.registerMessage(id++, JukeboxAudioMessage.class,
                JukeboxAudioMessage::encode,
                JukeboxAudioMessage::decode,
                JukeboxAudioMessage::handle);
        CHANNEL.registerMessage(id++, JukeboxStopMessage.class,
                JukeboxStopMessage::encode,
                JukeboxStopMessage::decode,
                JukeboxStopMessage::handle);
    }
}
