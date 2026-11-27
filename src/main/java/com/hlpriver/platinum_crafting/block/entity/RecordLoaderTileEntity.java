package com.hlpriver.platinum_crafting.block.entity;

import com.hlpriver.platinum_crafting.container.RecordLoaderContainer;
import com.hlpriver.platinum_crafting.network.MNetwork;
import com.hlpriver.platinum_crafting.network.RecordLoaderActionMessage;
import com.hlpriver.platinum_crafting.network.RecordLoaderPlayMessage;
import com.hlpriver.platinum_crafting.network.RecordLoaderSyncMessage;
import com.hlpriver.platinum_crafting.registry.MItems;
import com.hlpriver.platinum_crafting.registry.MTileEntities;
import com.hlpriver.platinum_crafting.util.PlatinumDiscs;
import com.hlpriver.platinum_crafting.util.RecordFiles;
import com.hlpriver.platinum_crafting.util.RecordLoaderStatus;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.inventory.container.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.server.SUpdateTileEntityPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tileentity.ITickableTileEntity;
import net.minecraft.util.Direction;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraftforge.fml.network.PacketDistributor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.annotation.Nullable;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

/**
 * Block entity behind the platinum record loader.
 *
 * <p>All the work happens server side: the client only picks a file path and
 * presses buttons, every check and the actual copy into
 * {@code <world>/Platinum} is done here. The client receives a lightweight
 * sync packet for the GUI and, when the player asks for a preview, an absolute
 * path it can play locally.</p>
 */
public class RecordLoaderTileEntity extends BasicLootTileEntity implements ITickableTileEntity {
    public static final int SLOT_INPUT = 0;
    public static final int SLOT_OUTPUT = 1;
    public static final int INVENTORY_SIZE = 2;

    /** How long a disc takes to burn, in ticks (3 seconds). */
    public static final int RECORD_TICKS = 60;
    private static final int SYNC_INTERVAL = 5;
    private static final double MAX_USE_DISTANCE_SQ = 64.0D;

    private static final String TAG_SELECTED_FILE = "SelectedFile";
    private static final String TAG_COPIED_FILE = "CopiedFile";
    private static final String TAG_RECORDING = "Recording";
    private static final String TAG_PROGRESS = "Progress";
    private static final String TAG_LAST_SUCCESS = "LastSuccess";

    private static final Logger LOGGER = LogManager.getLogger();

    private final Set<ServerPlayerEntity> viewers = new HashSet<>();

    /** Absolute path picked by the player, empty when nothing is selected. */
    private String selectedFile = "";
    /** Path inside the world save ({@code Platinum/xxx.ogg}) once copied. */
    private String copiedFile = "";
    /** Last status produced by a button press, shown as a transient message. */
    private RecordLoaderStatus status = RecordLoaderStatus.IDLE;
    /** Optional format argument for {@link #status} (a file name, usually). */
    private String statusDetail = "";
    private int progress;
    private boolean recording;
    private boolean lastSuccess;

    public RecordLoaderTileEntity() {
        super(MTileEntities.RECORD_LOADER.get());
    }

    // ------------------------------------------------------------------
    // Inventory / container plumbing
    // ------------------------------------------------------------------

    @Override
    public int getSizeInventory() {
        return INVENTORY_SIZE;
    }

    @Override
    protected ITextComponent getDefaultName() {
        return new TranslationTextComponent("container.platinum_crafting.record_loader");
    }

    @Override
    protected Container createMenu(int id, PlayerInventory playerInventory) {
        if (playerInventory.player instanceof ServerPlayerEntity) {
            this.addViewer((ServerPlayerEntity) playerInventory.player);
        }
        return new RecordLoaderContainer(id, playerInventory, this);
    }

    @Override
    public void writeScreenOpeningData(ServerPlayerEntity player, PacketBuffer buffer) {
        buffer.writeBlockPos(this.getPos());
    }

    /**
     * The input slot accepts blank discs (to record) and already recorded discs
     * (so the GUI can explain why nothing will happen).
     */
    public static boolean acceptsInput(ItemStack stack) {
        return PlatinumDiscs.isBlankDisc(stack) || PlatinumDiscs.isRecorded(stack);
    }

    @Override
    public boolean canInsertItem(int index, ItemStack stack, @Nullable Direction direction) {
        return index == SLOT_INPUT && acceptsInput(stack);
    }

    @Override
    public boolean canExtractItem(int index, ItemStack stack, @Nullable Direction direction) {
        return index == SLOT_OUTPUT;
    }

    // ------------------------------------------------------------------
    // Persistence
    // ------------------------------------------------------------------

    @Override
    public CompoundNBT write(CompoundNBT compound) {
        super.write(compound);
        compound.putString(TAG_SELECTED_FILE, this.selectedFile);
        compound.putString(TAG_COPIED_FILE, this.copiedFile);
        compound.putBoolean(TAG_RECORDING, this.recording);
        compound.putInt(TAG_PROGRESS, this.progress);
        compound.putBoolean(TAG_LAST_SUCCESS, this.lastSuccess);
        return compound;
    }

    @Override
    public void read(BlockState state, CompoundNBT nbt) {
        super.read(state, nbt);
        this.selectedFile = nbt.getString(TAG_SELECTED_FILE);
        this.copiedFile = nbt.getString(TAG_COPIED_FILE);
        this.recording = nbt.getBoolean(TAG_RECORDING);
        this.progress = nbt.getInt(TAG_PROGRESS);
        this.lastSuccess = nbt.getBoolean(TAG_LAST_SUCCESS);
    }

    /** Keeps nearby clients up to date when the chunk is sent to them. */
    @Override
    public CompoundNBT getUpdateTag() {
        return this.write(new CompoundNBT());
    }

    @Override
    public void handleUpdateTag(BlockState state, CompoundNBT tag) {
        this.read(state, tag);
    }

    @Nullable
    @Override
    public SUpdateTileEntityPacket getUpdatePacket() {
        return new SUpdateTileEntityPacket(this.pos, 1, this.getUpdateTag());
    }

    @Override
    public void onDataPacket(NetworkManager net, SUpdateTileEntityPacket packet) {
        this.read(this.getBlockState(), packet.getNbtCompound());
    }

    @Override
    public void remove() {
        super.remove();
        this.viewers.clear();
    }

    // ------------------------------------------------------------------
    // Ticking: burn progress
    // ------------------------------------------------------------------

    @Override
    public void tick() {
        if (this.world == null || this.world.isRemote) {
            return;
        }
        if (this.recording) {
            ++this.progress;
            if (this.progress >= RECORD_TICKS) {
                this.finishRecording();
            } else if (this.progress % SYNC_INTERVAL == 0) {
                this.sync();
            }
            return;
        }
        if (this.lastSuccess && !PlatinumDiscs.isRecorded(this.getStackInSlot(SLOT_OUTPUT))) {
            this.lastSuccess = false;
            this.markDirty();
            this.sync();
        }
    }

    // ------------------------------------------------------------------
    // Actions requested by the GUI
    // ------------------------------------------------------------------

    /**
     * Entry point for {@link RecordLoaderActionMessage}. Runs on the server
     * thread and always ends by sending a fresh sync packet back.
     */
    public void handleAction(ServerPlayerEntity player, int actionId, String path) {
        if (this.world == null || this.world.isRemote) {
            return;
        }
        double dx = player.getPosX() - (this.pos.getX() + 0.5D);
        double dy = player.getPosY() - (this.pos.getY() + 0.5D);
        double dz = player.getPosZ() - (this.pos.getZ() + 0.5D);
        if (dx * dx + dy * dy + dz * dz > MAX_USE_DISTANCE_SQ) {
            this.setMessage(RecordLoaderStatus.TOO_FAR);
            this.sync();
            return;
        }

        switch (actionId) {
            case RecordLoaderActionMessage.ACTION_SET_FILE:
                this.selectFile(path);
                break;
            case RecordLoaderActionMessage.ACTION_VERIFY:
                this.verify();
                break;
            case RecordLoaderActionMessage.ACTION_START:
                this.startRecording();
                break;
            case RecordLoaderActionMessage.ACTION_PLAY:
                this.sendPlayback(player);
                break;
            case RecordLoaderActionMessage.ACTION_HELLO:
                // Opening the GUI only needs a sync, nothing else to do.
                break;
            default:
                this.setMessage(RecordLoaderStatus.INVALID_ACTION);
                break;
        }
        this.sync();
    }

    /** Remembers (and validates) the file chosen in the native file dialog. */
    private void selectFile(String path) {
        if (this.recording) {
            this.setMessage(RecordLoaderStatus.RECORDING);
            return;
        }
        File file = path == null || path.isEmpty() ? null : new File(path);
        if (file == null || !RecordFiles.isValidOgg(file)) {
            this.selectedFile = "";
            this.copiedFile = "";
            this.lastSuccess = false;
            this.setMessage(RecordLoaderStatus.INVALID_FILE);
            this.markDirty();
            return;
        }
        this.selectedFile = file.getAbsolutePath();
        this.copiedFile = "";
        this.lastSuccess = false;
        this.setMessage(RecordLoaderStatus.FILE_SELECTED, file.getName());
        this.markDirty();
    }

    /** "校验刻录状态" button. */
    private void verify() {
        RecordLoaderStatus problem = this.checkReady();
        if (problem != null) {
            this.setMessage(problem);
        } else {
            this.setMessage(RecordLoaderStatus.READY);
        }
    }

    /**
     * Full set of preconditions for a recording.
     *
     * @return {@code null} when everything is in place, otherwise the reason
     */
    @Nullable
    private RecordLoaderStatus checkReady() {
        if (this.recording) {
            return RecordLoaderStatus.RECORDING;
        }
        ItemStack input = this.getStackInSlot(SLOT_INPUT);
        if (input.isEmpty()) {
            return RecordLoaderStatus.NO_DISC;
        }
        if (PlatinumDiscs.isRecorded(input)) {
            return RecordLoaderStatus.ALREADY_RECORDED;
        }
        if (!PlatinumDiscs.isBlankDisc(input)) {
            return RecordLoaderStatus.NO_DISC;
        }
        if (this.selectedFile.isEmpty()) {
            return RecordLoaderStatus.NO_FILE;
        }
        if (!RecordFiles.isValidOgg(new File(this.selectedFile))) {
            return RecordLoaderStatus.INVALID_FILE;
        }
        if (!this.getStackInSlot(SLOT_OUTPUT).isEmpty()) {
            return RecordLoaderStatus.OUTPUT_OCCUPIED;
        }
        return null;
    }

    /**
     * "开始刻录" button. Copies the ogg into the world's {@code Platinum}
     * folder first, then starts the timed burn.
     */
    private void startRecording() {
        if (this.recording) {
            this.setMessage(RecordLoaderStatus.RECORDING);
            return;
        }
        RecordLoaderStatus problem = this.checkReady();
        if (problem != null) {
            this.setMessage(problem);
            return;
        }
        MinecraftServer server = this.world == null ? null : this.world.getServer();
        if (server == null) {
            this.setMessage(RecordLoaderStatus.COPY_FAILED);
            return;
        }
        try {
            File source = new File(this.selectedFile);
            File copied = RecordFiles.copyToWorld(server, source);
            this.copiedFile = RecordFiles.toWorldRelativePath(server, copied);
        } catch (Exception exception) {
            LOGGER.error("Failed to copy {} into the world Platinum folder", this.selectedFile, exception);
            this.copiedFile = "";
            this.setMessage(RecordLoaderStatus.COPY_FAILED);
            return;
        }
        this.recording = true;
        this.progress = 0;
        this.lastSuccess = false;
        this.setMessage(RecordLoaderStatus.RECORDING);
        this.markDirty();
        this.sync();
    }

    /** Creates the finished disc once the burn timer runs out. */
    private void finishRecording() {
        ItemStack input = this.getStackInSlot(SLOT_INPUT);
        ItemStack output = this.getStackInSlot(SLOT_OUTPUT);
        if (this.copiedFile.isEmpty() || input.isEmpty()
                || !PlatinumDiscs.isBlankDisc(input) || !output.isEmpty()) {
            this.recording = false;
            this.progress = 0;
            this.setMessage(output.isEmpty() ? RecordLoaderStatus.NO_DISC : RecordLoaderStatus.OUTPUT_OCCUPIED);
            this.markDirty();
            this.sync();
            return;
        }

        long size = 0L;
        try {
            File copied = RecordFiles.resolveWorldRelativePath(
                    this.world == null ? null : this.world.getServer(), this.copiedFile);
            size = copied.length();
        } catch (IOException ignored) {
            // The size is informational only; a recorded disc without it is fine.
        }

        ItemStack disc = PlatinumDiscs.createRecordedDisc(
                MItems.PLATINUM_BLANK_DISC.get(),
                RecordFiles.baseName(new File(this.copiedFile)),
                this.copiedFile,
                this.selectedFile,
                size);

        input.shrink(1);
        if (input.isEmpty()) {
            this.setInventorySlotContents(SLOT_INPUT, ItemStack.EMPTY);
        }
        this.setInventorySlotContents(SLOT_OUTPUT, disc);

        this.recording = false;
        this.progress = RECORD_TICKS;
        this.lastSuccess = true;
        this.setMessage(RecordLoaderStatus.SUCCESS);
        this.playSuccessSound();
        this.markDirty();
        this.sync();
    }

    /**
     * "播放试听" button. The server decides what to play (the recorded disc in
     * the output slot wins over the selected file) and tells the client the
     * absolute path; the client then decodes and plays it.
     */
    private void sendPlayback(ServerPlayerEntity player) {
        File target = null;
        String name = "";
        ItemStack output = this.getStackInSlot(SLOT_OUTPUT);
        if (PlatinumDiscs.isRecorded(output)) {
            String relative = PlatinumDiscs.getRecordedFile(output);
            name = PlatinumDiscs.getRecordName(output);
            if (!relative.isEmpty() && this.world != null) {
                try {
                    target = RecordFiles.resolveWorldRelativePath(this.world.getServer(), relative);
                } catch (IOException ignored) {
                    target = null;
                }
            }
        } else if (!this.selectedFile.isEmpty()) {
            target = new File(this.selectedFile);
            name = RecordFiles.baseName(target);
        }

        if (target == null || !target.isFile()) {
            this.setMessage(RecordLoaderStatus.NOT_PLAYABLE);
            return;
        }
        MNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player),
                new RecordLoaderPlayMessage(this.pos, target.getAbsolutePath(), name));
    }

    private void playSuccessSound() {
        if (this.world == null) {
            return;
        }
        this.world.playSound(null, this.pos, SoundEvents.BLOCK_NOTE_BLOCK_PLING,
                SoundCategory.BLOCKS, 0.7F, 1.4F);
    }

    private void setMessage(RecordLoaderStatus status, Object... args) {
        this.status = status;
        StringBuilder detail = new StringBuilder();
        for (Object arg : args) {
            if (arg == null) {
                continue;
            }
            if (detail.length() > 0) {
                detail.append(' ');
            }
            detail.append(arg);
        }
        this.statusDetail = detail.toString();
    }

    // ------------------------------------------------------------------
    // Client synchronisation
    // ------------------------------------------------------------------

    public void addViewer(ServerPlayerEntity player) {
        this.viewers.add(player);
        this.sync(player);
    }

    public void removeViewer(ServerPlayerEntity player) {
        this.viewers.remove(player);
    }

    /** Sends the current state to everybody who has the GUI open. */
    public void sync() {
        if (this.world == null || this.world.isRemote || this.viewers.isEmpty()) {
            return;
        }
        for (ServerPlayerEntity viewer : new ArrayList<>(this.viewers)) {
            this.sync(viewer);
        }
    }

    private void sync(ServerPlayerEntity viewer) {
        if (viewer == null || viewer.connection == null) {
            this.viewers.remove(viewer);
            return;
        }
        try {
            MNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> viewer),
                    new RecordLoaderSyncMessage(this.pos, this.selectedFile, this.copiedFile,
                            this.status, this.statusDetail, this.progress, this.recording,
                            this.lastSuccess));
        } catch (RuntimeException exception) {
            // The player probably disconnected between two ticks.
            this.viewers.remove(viewer);
            LOGGER.debug("Could not send record loader sync to {}", viewer.getName().getString(), exception);
        }
    }

    /**
     * Client side: applies a sync packet. Only called from the network handler
     * on the client thread.
     */
    public void applySync(String selectedFile, String copiedFile, RecordLoaderStatus status,
                          String statusDetail, int progress, boolean recording, boolean lastSuccess) {
        this.selectedFile = selectedFile == null ? "" : selectedFile;
        this.copiedFile = copiedFile == null ? "" : copiedFile;
        this.status = status == null ? RecordLoaderStatus.IDLE : status;
        this.statusDetail = statusDetail == null ? "" : statusDetail;
        this.progress = progress;
        this.recording = recording;
        this.lastSuccess = lastSuccess;
    }

    // ------------------------------------------------------------------
    // Getters used by the GUI
    // ------------------------------------------------------------------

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
