package com.hlpriver.platinum_crafting.client;

import com.hlpriver.platinum_crafting.block.entity.RecordLoaderTileEntity;
import com.hlpriver.platinum_crafting.client.audio.JukeboxRecordAudio;
import com.hlpriver.platinum_crafting.client.audio.RecordLoaderAudio;
import com.hlpriver.platinum_crafting.network.JukeboxAudioMessage;
import com.hlpriver.platinum_crafting.network.JukeboxStopMessage;
import com.hlpriver.platinum_crafting.network.RecordLoaderPlayMessage;
import com.hlpriver.platinum_crafting.network.RecordLoaderSyncMessage;
import net.minecraft.client.Minecraft;
import net.minecraft.tileentity.TileEntity;

/**
 * Client-only halves of the network messages. Kept in one class so the common
 * packet classes never touch a client-only type directly.
 */
public final class ClientRecordLoader {
    private ClientRecordLoader() {
    }

    public static void handleSync(RecordLoaderSyncMessage message) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.world == null) {
            return;
        }
        TileEntity tileEntity = minecraft.world.getTileEntity(message.getPos());
        if (tileEntity instanceof RecordLoaderTileEntity) {
            ((RecordLoaderTileEntity) tileEntity).applySync(
                    message.getSelectedFile(),
                    message.getCopiedFile(),
                    message.getStatus(),
                    message.getStatusDetail(),
                    message.getProgress(),
                    message.isRecording(),
                    message.isLastSuccess());
        }
    }

    public static void handlePlay(RecordLoaderPlayMessage message) {
        RecordLoaderAudio.play(message.getPath(), message.getName());
    }

    public static void handleJukeboxAudio(JukeboxAudioMessage message) {
        JukeboxRecordAudio.play(message.getPos(), message.getPath(), message.getName());
    }

    public static void handleJukeboxStop(JukeboxStopMessage message) {
        JukeboxRecordAudio.stop(message.getPos());
    }
}
