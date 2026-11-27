package com.hlpriver.platinum_crafting.client.renderer.tileentity;

import com.hlpriver.platinum_crafting.block.custom.AbstractPlatinumChestBlock;
import com.hlpriver.platinum_crafting.block.entity.AbstractPlatinumChestTileEntity;
import com.hlpriver.platinum_crafting.registry.MBlocks;
import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import net.minecraft.block.BlockState;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.model.ModelRenderer;
import net.minecraft.client.renderer.tileentity.TileEntityRenderer;
import net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher;
import net.minecraft.util.Direction;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.vector.Vector3f;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * Renders both platinum chests with vanilla's chest geometry and the supplied
 * {@code textures/entity/chest/normal.png} texture.
 *
 * <p>The geometry below is the same as vanilla's
 * {@code ChestTileEntityRenderer}: a 14 x 10 x 14 base, a 14 x 5 x 14 lid and
 * the small latch. Keeping the vanilla UV layout means the existing 64 x 64
 * chest texture can be used as-is.</p>
 */
@OnlyIn(Dist.CLIENT)
public class PlatinumChestRenderer<T extends AbstractPlatinumChestTileEntity> extends TileEntityRenderer<T> {

    private final ModelRenderer lid;
    private final ModelRenderer bottom;
    private final ModelRenderer latch;
    private final ResourceLocation texture;

    public PlatinumChestRenderer(TileEntityRendererDispatcher dispatcher, ResourceLocation texture) {
        super(dispatcher);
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
    public void render(T tileEntity, float partialTicks, MatrixStack matrixStack,
                       IRenderTypeBuffer buffer, int combinedLight, int combinedOverlay) {
        BlockState state = tileEntity.getWorld() == null
                ? MBlocks.PLATINUM_CHEST.get().getDefaultState()
                : tileEntity.getBlockState();

        Direction facing = state.hasProperty(AbstractPlatinumChestBlock.FACING)
                ? state.get(AbstractPlatinumChestBlock.FACING)
                : Direction.SOUTH;

        // Vanilla's easing curve: closed = 0, fully open = 1.
        float openAmount = 1.0F - tileEntity.getLidAngle(partialTicks);
        openAmount = 1.0F - openAmount * openAmount * openAmount;
        float lidRotation = -(openAmount * ((float) Math.PI / 2.0F));

        matrixStack.push();
        matrixStack.translate(0.5D, 0.5D, 0.5D);
        matrixStack.rotate(Vector3f.YP.rotationDegrees(-facing.getHorizontalAngle()));
        matrixStack.translate(-0.5D, -0.5D, -0.5D);

        this.lid.rotateAngleX = lidRotation;
        this.latch.rotateAngleX = lidRotation;

        IVertexBuilder vertexBuilder = buffer.getBuffer(RenderType.getEntityCutout(this.texture));
        this.lid.render(matrixStack, vertexBuilder, combinedLight, combinedOverlay);
        this.latch.render(matrixStack, vertexBuilder, combinedLight, combinedOverlay);
        this.bottom.render(matrixStack, vertexBuilder, combinedLight, combinedOverlay);

        matrixStack.pop();
    }
}
