package com.hlpriver.platinum_crafting.screen;

import com.hlpriver.platinum_crafting.block.entity.RecordLoaderTileEntity;
import com.hlpriver.platinum_crafting.client.RecordFileDialog;
import com.hlpriver.platinum_crafting.client.audio.RecordLoaderAudio;
import com.hlpriver.platinum_crafting.client.gui.PlatinumButton;
import com.hlpriver.platinum_crafting.container.RecordLoaderContainer;
import com.hlpriver.platinum_crafting.core.PlatinumCore;
import com.hlpriver.platinum_crafting.network.MNetwork;
import com.hlpriver.platinum_crafting.network.RecordLoaderActionMessage;
import com.hlpriver.platinum_crafting.util.PlatinumDiscs;
import com.hlpriver.platinum_crafting.util.RecordLoaderStatus;
import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.screen.inventory.ContainerScreen;
import net.minecraft.client.gui.screen.inventory.InventoryScreen;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Util;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TranslationTextComponent;

/**
 * GUI of the platinum record loader.
 *
 * <p>The layout follows {@code recordloader.png} exactly:</p>
 * <ul>
 *   <li>player preview in the black box at the top left,</li>
 *   <li>four buttons (open file / verify / start / preview),</li>
 *   <li>input disc slot, output disc slot and the black status bar.</li>
 * </ul>
 *
 * <p>All strings are translation keys so the GUI is fully localisable.</p>
 */
public class RecordLoaderScreen extends ContainerScreen<RecordLoaderContainer> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(PlatinumCore.MOD_ID, "textures/gui/container/recordloader.png");

    private static final int GUI_WIDTH = 236;
    private static final int GUI_HEIGHT = 166;

    private static final int PREVIEW_X = 8;
    private static final int PREVIEW_Y = 8;
    private static final int PREVIEW_WIDTH = 49;
    private static final int PREVIEW_HEIGHT = 70;

    private static final int BAR_X = 63;
    private static final int BAR_Y = 69;
    private static final int BAR_WIDTH = 163;
    private static final int BAR_HEIGHT = 10;

    private static final int BUTTON_WIDTH = 80;
    private static final int BUTTON_HEIGHT = 15;
    private static final int BUTTON_LEFT_X = 63;
    private static final int BUTTON_RIGHT_X = 146;
    private static final int BUTTON_TOP_Y = 10;
    private static final int BUTTON_BOTTOM_Y = 28;

    private static final int INPUT_SLOT_X = 116;
    private static final int INPUT_SLOT_Y = 47;
    private static final int OUTPUT_SLOT_X = 158;
    private static final int OUTPUT_SLOT_Y = 47;

    private static final int PREVIEW_SCALE = 30;
    private static final float MIN_TEXT_SCALE = 0.5F;
    private static final long MESSAGE_MILLIS = 6000L;

    private static final int COLOR_ERROR = 0xFFFF5555;
    private static final int COLOR_SUCCESS = 0xFF66FF66;
    private static final int COLOR_PROGRESS = 0xFFFFD54F;
    private static final int COLOR_INFO = 0xFFE8E8E8;
    private static final int COLOR_MUTED = 0xFF9E9E9E;

    private static final String KEY_PREFIX = "gui.platinum_crafting.record_loader.";

    private PlatinumButton openButton;
    private PlatinumButton verifyButton;
    private PlatinumButton startButton;
    private PlatinumButton playButton;

    private RecordLoaderStatus lastStatus = RecordLoaderStatus.IDLE;
    private String lastStatusDetail = "";
    private long messageTimestamp;
    private ITextComponent localError;
    private long localErrorTimestamp;

    private String trimCacheKey = "";
    private String trimCacheValue = "";

    public RecordLoaderScreen(RecordLoaderContainer container, PlayerInventory playerInventory,
                              ITextComponent title) {
        super(container, playerInventory, title);
        this.xSize = GUI_WIDTH;
        this.ySize = GUI_HEIGHT;
    }

    // ------------------------------------------------------------------
    // Setup
    // ------------------------------------------------------------------

    @Override
    protected void init() {
        super.init();
        this.guiLeft = (this.width - this.xSize) / 2;
        this.guiTop = (this.height - this.ySize) / 2;

        int left = this.guiLeft + BUTTON_LEFT_X;
        int right = this.guiLeft + BUTTON_RIGHT_X;
        int top = this.guiTop + BUTTON_TOP_Y;
        int bottom = this.guiTop + BUTTON_BOTTOM_Y;

        this.openButton = this.addButton(new PlatinumButton(left, top, BUTTON_WIDTH, BUTTON_HEIGHT,
                this.key("button.open_file"), this.key("tooltip.open_file"),
                button -> this.openFileDialog()));
        this.verifyButton = this.addButton(new PlatinumButton(right, top, BUTTON_WIDTH, BUTTON_HEIGHT,
                this.key("button.verify"), this.key("tooltip.verify"),
                button -> this.sendAction(RecordLoaderActionMessage.ACTION_VERIFY)));
        this.startButton = this.addButton(new PlatinumButton(left, bottom, BUTTON_WIDTH, BUTTON_HEIGHT,
                this.key("button.start"), this.key("tooltip.start"),
                button -> this.sendAction(RecordLoaderActionMessage.ACTION_START)));
        this.playButton = this.addButton(new PlatinumButton(right, bottom, BUTTON_WIDTH, BUTTON_HEIGHT,
                this.key("button.play"), this.key("tooltip.play"),
                button -> this.togglePlayback()));

        // Ask the server for the current state (a machine can be reopened later).
        this.sendAction(RecordLoaderActionMessage.ACTION_HELLO);
    }

    private ITextComponent key(String path) {
        return new TranslationTextComponent(KEY_PREFIX + path);
    }

    /**
     * A player can walk away while a song plays, so make sure closing the GUI
     * also stops the preview.
     */
    @Override
    public void onClose() {
        RecordLoaderAudio.stop();
        super.onClose();
    }

    // ------------------------------------------------------------------
    // Per tick housekeeping
    // ------------------------------------------------------------------

    @Override
    public void tick() {
        super.tick();

        String playbackError = RecordLoaderAudio.consumeError();
        if (playbackError != null) {
            this.localError = new TranslationTextComponent(
                    KEY_PREFIX + "status.play_failed", playbackError);
            this.localErrorTimestamp = Util.milliTime();
        }

        RecordLoaderTileEntity tileEntity = this.getTileEntity();
        if (tileEntity != null) {
            RecordLoaderStatus status = tileEntity.getStatus();
            String detail = tileEntity.getStatusDetail();
            if (status != this.lastStatus || !detail.equals(this.lastStatusDetail)) {
                this.lastStatus = status;
                this.lastStatusDetail = detail;
                this.messageTimestamp = Util.milliTime();
            }
            if (this.startButton != null) {
                this.startButton.active = !tileEntity.isRecording();
            }
        }
        if (this.playButton != null) {
            this.playButton.setMessage(this.key(RecordLoaderAudio.isPlaying()
                    ? "button.stop" : "button.play"));
        }
    }

    // ------------------------------------------------------------------
    // Rendering
    // ------------------------------------------------------------------

    @Override
    public void render(MatrixStack matrixStack, int mouseX, int mouseY, float partialTicks) {
        this.renderBackground(matrixStack);
        super.render(matrixStack, mouseX, mouseY, partialTicks);
        this.renderHoveredTooltip(matrixStack, mouseX, mouseY);
        this.renderExtraTooltips(matrixStack, mouseX, mouseY);
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(MatrixStack matrixStack, float partialTicks,
                                                   int mouseX, int mouseY) {
        RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        if (this.minecraft != null) {
            this.minecraft.getTextureManager().bindTexture(TEXTURE);
        }
        this.blit(matrixStack, this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);

        this.drawPlayerPreview(matrixStack, mouseX, mouseY);
        this.drawProgressBar(matrixStack);
    }

    /** Renders the player entity inside the black box of the texture. */
    private void drawPlayerPreview(MatrixStack matrixStack, int mouseX, int mouseY) {
        if (this.minecraft == null || this.minecraft.player == null) {
            return;
        }
        int centerX = this.guiLeft + PREVIEW_X + PREVIEW_WIDTH / 2;
        int feetY = this.guiTop + PREVIEW_Y + PREVIEW_HEIGHT - 2;
        // Same convention as the vanilla inventory: the entity position minus the
        // mouse position, so the head follows the cursor.
        float lookX = (float) (centerX - mouseX);
        float lookY = (float) ((this.guiTop + PREVIEW_Y + 22) - mouseY);
        InventoryScreen.drawEntityOnScreen(centerX, feetY, PREVIEW_SCALE, lookX, lookY,
                this.minecraft.player);
    }

    /** Thin progress line inside the bottom of the status bar while burning. */
    private void drawProgressBar(MatrixStack matrixStack) {
        RecordLoaderTileEntity tileEntity = this.getTileEntity();
        if (tileEntity == null || !tileEntity.isRecording()) {
            return;
        }
        float ratio = Math.min(1.0F, tileEntity.getProgress()
                / (float) RecordLoaderTileEntity.RECORD_TICKS);
        int width = Math.round((BAR_WIDTH - 2) * ratio);
        int x1 = this.guiLeft + BAR_X + 1;
        int y1 = this.guiTop + BAR_Y + BAR_HEIGHT - 2;
        this.fill(matrixStack, x1, y1, x1 + width, y1 + 1, COLOR_PROGRESS);
    }

    @Override
    protected void drawGuiContainerForegroundLayer(MatrixStack matrixStack, int mouseX, int mouseY) {
        this.drawStatusBar(matrixStack);
    }

    /**
     * Decides what the black bar shows, in priority order:
     * already recorded disc &gt; burning &gt; success &gt; transient message &gt; path.
     */
    private void drawStatusBar(MatrixStack matrixStack) {
        RecordLoaderTileEntity tileEntity = this.getTileEntity();
        ItemStack input = this.getLoaderStack(RecordLoaderTileEntity.SLOT_INPUT);
        ItemStack output = this.getLoaderStack(RecordLoaderTileEntity.SLOT_OUTPUT);
        long now = Util.milliTime();

        if (PlatinumDiscs.isRecorded(input)) {
            this.drawBarText(matrixStack, RecordLoaderStatus.ALREADY_RECORDED.getText(), COLOR_ERROR);
            return;
        }
        if (tileEntity == null) {
            this.drawBarText(matrixStack, this.key("no_file"), COLOR_MUTED);
            return;
        }
        if (tileEntity.isRecording()) {
            int percent = Math.min(100, Math.round(100.0F * tileEntity.getProgress()
                    / RecordLoaderTileEntity.RECORD_TICKS));
            this.drawBarText(matrixStack,
                    new TranslationTextComponent(KEY_PREFIX + "progress", percent), COLOR_PROGRESS);
            return;
        }
        if (tileEntity.isLastSuccess() && PlatinumDiscs.isRecorded(output)) {
            this.drawBarText(matrixStack, RecordLoaderStatus.SUCCESS.getText(), COLOR_SUCCESS);
            return;
        }
        if (this.localError != null && now - this.localErrorTimestamp < MESSAGE_MILLIS) {
            this.drawBarText(matrixStack, this.localError, COLOR_ERROR);
            return;
        }
        RecordLoaderStatus status = tileEntity.getStatus();
        if (isTransient(status) && now - this.messageTimestamp < MESSAGE_MILLIS) {
            this.drawBarText(matrixStack, status.getText(tileEntity.getStatusDetail()),
                    status.isError() ? COLOR_ERROR : (status == RecordLoaderStatus.READY
                            ? COLOR_SUCCESS : COLOR_INFO));
            return;
        }
        if (!tileEntity.getSelectedFile().isEmpty()) {
            this.drawBarText(matrixStack,
                    new TranslationTextComponent(KEY_PREFIX + "path", tileEntity.getSelectedFile()),
                    COLOR_INFO);
        } else {
            this.drawBarText(matrixStack, this.key("no_file"), COLOR_MUTED);
        }
    }

    private static boolean isTransient(RecordLoaderStatus status) {
        // FILE_SELECTED intentionally falls through to the path line: picking a
        // file should immediately show "当前刻录文件为:..." in the black bar.
        return status != RecordLoaderStatus.IDLE
                && status != RecordLoaderStatus.FILE_SELECTED
                && status != RecordLoaderStatus.RECORDING
                && status != RecordLoaderStatus.SUCCESS
                && status != RecordLoaderStatus.ALREADY_RECORDED;
    }

    /**
     * Draws one line of text centred in the black bar, shrinking (and if
     * necessary trimming the front of a long path) so it never leaves the box.
     */
    private void drawBarText(MatrixStack matrixStack, ITextComponent component, int color) {
        String text = component.getString();
        int maxWidth = BAR_WIDTH - 4;
        int textWidth = this.font.getStringWidth(text);
        float scale = textWidth <= maxWidth
                ? 1.0F
                : Math.max(MIN_TEXT_SCALE, maxWidth / (float) textWidth);
        if (textWidth * scale > maxWidth) {
            text = this.trimStart(text, (int) (maxWidth / scale));
            textWidth = this.font.getStringWidth(text);
        }
        float x = BAR_X + (BAR_WIDTH - textWidth * scale) / 2.0F;
        float y = BAR_Y + (BAR_HEIGHT - 9.0F * scale) / 2.0F;

        matrixStack.push();
        matrixStack.translate(x, y, 0.0F);
        matrixStack.scale(scale, scale, 1.0F);
        this.font.drawStringWithShadow(matrixStack, text, 0.0F, 0.0F, color);
        matrixStack.pop();
    }

    /**
     * Keeps the informative tail of a path (drive letter plus file name) and
     * replaces the head with an ellipsis. Memoised because it runs every frame.
     */
    private String trimStart(String text, int maxWidth) {
        String cacheKey = maxWidth + "|" + text;
        if (cacheKey.equals(this.trimCacheKey)) {
            return this.trimCacheValue;
        }
        String ellipsis = "...";
        String result = ellipsis;
        int index = text.length();
        while (index > 0) {
            String candidate = ellipsis + text.substring(index - 1);
            if (this.font.getStringWidth(candidate) > maxWidth) {
                break;
            }
            result = candidate;
            index--;
        }
        this.trimCacheKey = cacheKey;
        this.trimCacheValue = result;
        return result;
    }

    // ------------------------------------------------------------------
    // Tooltips
    // ------------------------------------------------------------------

    private void renderExtraTooltips(MatrixStack matrixStack, int mouseX, int mouseY) {
        for (PlatinumButton button : this.actionButtons()) {
            if (button != null && button.visible && button.isMouseOver(mouseX, mouseY)
                    && button.getTooltip() != null) {
                this.renderTooltip(matrixStack, button.getTooltip(), mouseX, mouseY);
                return;
            }
        }
        if (this.isPointInRegion(BAR_X, BAR_Y, BAR_WIDTH, BAR_HEIGHT, mouseX, mouseY)) {
            this.renderTooltip(matrixStack, this.buildBarTooltip(), mouseX, mouseY);
            return;
        }
        if (this.getLoaderStack(RecordLoaderTileEntity.SLOT_INPUT).isEmpty()
                && this.isPointInRegion(INPUT_SLOT_X - 1, INPUT_SLOT_Y - 1, 18, 18, mouseX, mouseY)) {
            this.renderTooltip(matrixStack, this.key("tooltip.input_slot"), mouseX, mouseY);
            return;
        }
        if (this.getLoaderStack(RecordLoaderTileEntity.SLOT_OUTPUT).isEmpty()
                && this.isPointInRegion(OUTPUT_SLOT_X - 1, OUTPUT_SLOT_Y - 1, 18, 18, mouseX, mouseY)) {
            this.renderTooltip(matrixStack, this.key("tooltip.output_slot"), mouseX, mouseY);
        }
    }

    private PlatinumButton[] actionButtons() {
        return new PlatinumButton[]{this.openButton, this.verifyButton, this.startButton, this.playButton};
    }

    private ITextComponent buildBarTooltip() {
        RecordLoaderTileEntity tileEntity = this.getTileEntity();
        if (tileEntity != null && !tileEntity.getSelectedFile().isEmpty()) {
            return new TranslationTextComponent(KEY_PREFIX + "path", tileEntity.getSelectedFile());
        }
        return this.key("no_file");
    }

    // ------------------------------------------------------------------
    // Actions
    // ------------------------------------------------------------------

    private void openFileDialog() {
        if (RecordFileDialog.isOpen()) {
            return;
        }
        RecordFileDialog.open(this::onFileChosen, throwable -> {
            this.localError = this.key("dialog_failed");
            this.localErrorTimestamp = Util.milliTime();
        });
    }

    private void onFileChosen(String absolutePath) {
        if (this.minecraft == null || this.minecraft.currentScreen != this) {
            // The player closed the screen while the dialog was open.
            return;
        }
        this.sendActionWithPath(RecordLoaderActionMessage.ACTION_SET_FILE, absolutePath);
    }

    private void togglePlayback() {
        if (RecordLoaderAudio.isPlaying()) {
            RecordLoaderAudio.stop();
        } else {
            this.sendAction(RecordLoaderActionMessage.ACTION_PLAY);
        }
    }

    private void sendAction(int action) {
        if (action == RecordLoaderActionMessage.ACTION_VERIFY
                || action == RecordLoaderActionMessage.ACTION_START) {
            // Keep the result of a repeated press visible even when the status
            // itself did not change.
            this.messageTimestamp = Util.milliTime();
        }
        this.sendActionWithPath(action, "");
    }

    private void sendActionWithPath(int action, String path) {
        if (this.minecraft == null || this.minecraft.getConnection() == null) {
            return;
        }
        RecordLoaderTileEntity tileEntity = this.getTileEntity();
        if (tileEntity == null) {
            return;
        }
        MNetwork.CHANNEL.sendToServer(new RecordLoaderActionMessage(tileEntity.getPos(), action, path));
    }

    // ------------------------------------------------------------------
    // Helpers
    // ------------------------------------------------------------------

    private RecordLoaderTileEntity getTileEntity() {
        return this.container == null ? null : this.container.getTileEntity();
    }

    private ItemStack getLoaderStack(int slot) {
        IInventory inventory = this.container.getLoaderInventory();
        if (inventory == null || slot < 0 || slot >= inventory.getSizeInventory()) {
            return ItemStack.EMPTY;
        }
        return inventory.getStackInSlot(slot);
    }
}
