package com.hlpriver.platinum_crafting.client.gui;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.util.text.ITextComponent;

/**
 * A button that uses vanilla's widget texture but can be any size.
 *
 * <p>Vanilla's {@code Button} only looks right at exactly 20 px height because
 * it samples a fixed 20 px tall sprite. The recording GUI's buttons are
 * 80 x 15, so this class draws the same {@code textures/gui/widgets.png}
 * sprite as a nine-slice (4 px caps, stretched middle) to keep the vanilla
 * bevel and hover/disabled states at the smaller size.</p>
 *
 * <p>The caption is scaled down when it would not fit, which matters for the
 * long Chinese labels such as "校验刻录状态".</p>
 */
public class PlatinumButton extends Button {
    private static final int SOURCE_WIDTH = 200;
    private static final int SOURCE_HEIGHT = 20;
    private static final int BORDER = 4;
    /** Vanilla sprite rows in widgets.png: normal / hovered / disabled. */
    private static final int SPRITE_TOP = 46;
    private static final int SPRITE_ROW_HEIGHT = 20;

    private final ITextComponent tooltip;

    public PlatinumButton(int x, int y, int width, int height, ITextComponent title,
                          ITextComponent tooltip, IPressable onPress) {
        super(x, y, width, height, title, onPress);
        this.tooltip = tooltip;
    }

    public ITextComponent getTooltip() {
        return this.tooltip;
    }

    @Override
    public void renderWidget(MatrixStack matrixStack, int mouseX, int mouseY, float partialTicks) {
        if (!this.visible) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        FontRenderer font = minecraft.fontRenderer;

        minecraft.getTextureManager().bindTexture(WIDGETS_LOCATION);
        RenderSystem.color4f(1.0F, 1.0F, 1.0F, this.alpha);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.enableDepthTest();

        int sprite = SPRITE_TOP + this.getYImage(this.isHovered()) * SPRITE_ROW_HEIGHT;
        this.drawNineSlice(matrixStack, this.x, this.y, this.width, this.height, 0, sprite);

        String caption = this.getMessage().getString();
        int textWidth = font.getStringWidth(caption);
        float scale = Math.min(1.0F, (this.width - 6) / (float) Math.max(1, textWidth));
        int color = this.getFGColor() | 0xFF000000;

        matrixStack.push();
        matrixStack.translate(this.x + this.width / 2.0F,
                this.y + (this.height - 8.0F * scale) / 2.0F, 0.0F);
        matrixStack.scale(scale, scale, 1.0F);
        font.drawStringWithShadow(matrixStack, caption, -textWidth / 2.0F, 0.0F, color);
        matrixStack.pop();
    }

    private void drawNineSlice(MatrixStack matrixStack, int x, int y, int width, int height,
                               int u, int v) {
        int left = Math.min(BORDER, width / 2);
        int right = Math.min(BORDER, width - left);
        int top = Math.min(BORDER, height / 2);
        int bottom = Math.min(BORDER, height - top);

        int middleWidth = width - left - right;
        int middleHeight = height - top - bottom;
        int sourceRight = SOURCE_WIDTH - right;

        // Corners.
        this.blit(matrixStack, x, y, u, v, left, top);
        this.blit(matrixStack, x + width - right, y, u + sourceRight, v, right, top);
        this.blit(matrixStack, x, y + height - bottom, u, v + SOURCE_HEIGHT - bottom, left, bottom);
        this.blit(matrixStack, x + width - right, y + height - bottom,
                u + sourceRight, v + SOURCE_HEIGHT - bottom, right, bottom);

        // Edges.
        this.blit(matrixStack, x + left, y, u + left, v, middleWidth, top);
        this.blit(matrixStack, x + left, y + height - bottom,
                u + left, v + SOURCE_HEIGHT - bottom, middleWidth, bottom);
        this.blit(matrixStack, x, y + top, u, v + top, left, middleHeight);
        this.blit(matrixStack, x + width - right, y + top,
                u + sourceRight, v + top, right, middleHeight);

        // Centre.
        this.blit(matrixStack, x + left, y + top, u + left, v + top, middleWidth, middleHeight);
    }
}
