package com.hlpriver.platinum_crafting.network;

import com.hlpriver.platinum_crafting.client.ClientRecordLoader;
import com.hlpriver.platinum_crafting.util.RecordLoaderStatus;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * Server to client: current state of one record loader, used to paint the GUI.
 */
public class RecordLoaderSyncMessage {
    private final BlockPos pos;
    private final String selectedFile;
    private final String copiedFile;
    private final RecordLoaderStatus status;
    private final String statusDetail;
    private final int progress;
    private final boolean recording;
    private final boolean lastSuccess;

    public RecordLoaderSyncMessage(BlockPos pos, String selectedFile, String copiedFile,
                                   RecordLoaderStatus status, String statusDetail,
                                   int progress, boolean recording, boolean lastSuccess) {
        this.pos = pos;
        this.selectedFile = selectedFile == null ? "" : selectedFile;
        this.copiedFile = copiedFile == null ? "" : copiedFile;
        this.status = status == null ? RecordLoaderStatus.IDLE : status;
        this.statusDetail = statusDetail == null ? "" : statusDetail;
        this.progress = progress;
        this.recording = recording;
        this.lastSuccess = lastSuccess;
    }

    public static void encode(RecordLoaderSyncMessage message, PacketBuffer buffer) {
        buffer.writeBlockPos(message.pos);
        buffer.writeString(message.selectedFile);
        buffer.writeString(message.copiedFile);
        buffer.writeInt(message.status.ordinal());
        buffer.writeString(message.statusDetail);
        buffer.writeInt(message.progress);
        buffer.writeBoolean(message.recording);
        buffer.writeBoolean(message.lastSuccess);
    }

    public static RecordLoaderSyncMessage decode(PacketBuffer buffer) {
        return new RecordLoaderSyncMessage(
                buffer.readBlockPos(),
                buffer.readString(),
                buffer.readString(),
                RecordLoaderStatus.byId(buffer.readInt()),
                buffer.readString(),
                buffer.readInt(),
                buffer.readBoolean(),
                buffer.readBoolean());
    }

    public static void handle(RecordLoaderSyncMessage message, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> ClientRecordLoader.handleSync(message)));
        context.setPacketHandled(true);
    }

    public BlockPos getPos() {
        return this.pos;
    }

    public String getSelectedFile() {
        return this.selectedFile;
    }

    public String getCopiedFile() {
        return this.copiedFile;
    }

    public RecordLoaderStatus getStatus() {
        return this.status;
    }

    public String getStatusDetail() {
        return this.statusDetail;
    }

    public int getProgress() {
        return this.progress;
    }

    public boolean isRecording() {
        return this.recording;
    }

    public boolean isLastSuccess() {
        return this.lastSuccess;
    }
}
