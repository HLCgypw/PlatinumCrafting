package com.hlpriver.platinum_crafting.client;

import com.hlpriver.platinum_crafting.client.renderer.item.PlatinumChestItemRenderer;
import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * Client-only item setup, kept in its own class so that the dedicated server
 * never has to load the chest item renderer.
 */
@OnlyIn(Dist.CLIENT)
public final class ClientChestItems {

    private ClientChestItems() {
    }

    public static void applyItemRenderer(Item.Properties properties, ResourceLocation texture) {
        properties.setISTER(() -> () -> new PlatinumChestItemRenderer(texture));
    }
}
