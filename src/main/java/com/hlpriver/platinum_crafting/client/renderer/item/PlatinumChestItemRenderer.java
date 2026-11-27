package com.hlpriver.platinum_crafting.client.renderer.item;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.model.ItemCameraTransforms;
import net.minecraft.client.renderer.model.ModelRenderer;
import net.minecraft.client.renderer.tileentity.ItemStackTileEntityRenderer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * Draws the platinum chest as an item (inventory, hand, item frames, ...).
 *
 * <p>Without this class the block item would be invisible: the block model is
 * intentionally empty because the chest is rendered by a block entity
 * renderer in the world, and a {@code builtin/entity} item model needs an
 * {@link ItemStackTileEntityRenderer} to supply the geometry.</p>
 */
@OnlyIn(Dist.CLIENT)
public class PlatinumChestItemRenderer extends ItemStackTileEntityRenderer {

    private final ModelRenderer lid;
    private final ModelRenderer bottom;
    private final ModelRenderer latch;
    private final ResourceLocation texture;

    public PlatinumChestItemRenderer(ResourceLocation texture) {
        this.texture = texture;

        this.bottom = new ModelRenderer(64, 64, 0, 19);
        this.bottom.addBox(1.0F, 0.0F, 1.0F, 14.0F, 10.0F, 14.0F, 0.0F);

        this.lid = new ModelRenderer(64, 64, 0, 0);
        this.lid.addBox(1.0F, 0.0F, 0.0F, 14.0F, 5.0F, 14.0F, 0.0F);
        this.lid.rotationPointY = 9.0F;
        this.lid.rotationPointZ = 1.0F;

        this.latch = new ModelRenderer(64, 64, 0, 0);
        this.latch.addBox(7.0F, -1.0F, 15.0F, 2.0F, 4.0F, 1.0F, 0.0F);
        this.latch.rotationPointY = 8.0F;
    }

    @Override
    public void func_239207_a_(ItemStack stack, ItemCameraTransforms.TransformType transformType,
                               MatrixStack matrixStack, IRenderTypeBuffer buffer,
                               int combinedLight, int combinedOverlay) {
        // ItemRenderer has already applied the display transform and shifted
        // the origin by (-0.5, -0.5, -0.5), so drawing in block coordinates
        // (0..1) centres the chest correctly.
        this.lid.rotateAngleX = 0.0F;
        this.latch.rotateAngleX = 0.0F;

        IVertexBuilder vertexBuilder = buffer.getBuffer(RenderType.getEntityCutout(this.texture));
        this.lid.render(matrixStack, vertexBuilder, combinedLight, combinedOverlay);
        this.latch.render(matrixStack, vertexBuilder, combinedLight, combinedOverlay);
        this.bottom.render(matrixStack, vertexBuilder, combinedLight, combinedOverlay);
    }
}
