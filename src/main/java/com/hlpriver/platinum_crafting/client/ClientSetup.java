package com.hlpriver.platinum_crafting.client;

import com.hlpriver.platinum_crafting.block.entity.ChestTileEntity;
import com.hlpriver.platinum_crafting.block.entity.ChestTileEntity1;
import com.hlpriver.platinum_crafting.client.renderer.tileentity.PlatinumChestRenderer;
import com.hlpriver.platinum_crafting.core.PlatinumCore;
import com.hlpriver.platinum_crafting.registry.MBlocks;
import com.hlpriver.platinum_crafting.registry.MContainers;
import com.hlpriver.platinum_crafting.registry.MItems;
import com.hlpriver.platinum_crafting.registry.MTileEntities;
import com.hlpriver.platinum_crafting.screen.ItemChestScreen;
import com.hlpriver.platinum_crafting.screen.MChestScreen;
import com.hlpriver.platinum_crafting.screen.MChestScreen1;
import com.hlpriver.platinum_crafting.screen.RecordLoaderScreen;
import com.hlpriver.platinum_crafting.util.MIModelProperties;
import net.minecraft.client.gui.ScreenManager;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.RenderTypeLookup;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

/**
 * All client-only setup lives here so that {@link PlatinumCore} never has to
 * reference a client renderer class. That is important on a dedicated server:
 * Forge strips client-only classes, and a reference from common code would make
 * the server fail to load the mod with
 * "Attempted to load ... for invalid dist DEDICATED_SERVER".
 */
@Mod.EventBusSubscriber(modid = PlatinumCore.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientSetup {

    private ClientSetup() {
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            RenderTypeLookup.setRenderLayer(MBlocks.PLATINUM_DOOR.get(), RenderType.getCutout());
            RenderTypeLookup.setRenderLayer(MBlocks.PLATINUM_TRAPDOOR.get(), RenderType.getCutout());
            RenderTypeLookup.setRenderLayer(MBlocks.LSITTING.get(), RenderType.getCutout());
            RenderTypeLookup.setRenderLayer(MBlocks.FLAG_CHINA.get(), RenderType.getCutout());

            ScreenManager.registerFactory(MContainers.CHEST_9X9_CONTAINER.get(), MChestScreen::new);
            ScreenManager.registerFactory(MContainers.CHEST_10X10_CONTAINER.get(), MChestScreen1::new);
            ScreenManager.registerFactory(MContainers.PORTABLE_CHEST_CONTAINER.get(), ItemChestScreen::new);
            ScreenManager.registerFactory(MContainers.RECORD_LOADER.get(), RecordLoaderScreen::new);

            // The visible chest is an entity model, not a baked block model.
            ClientRegistry.bindTileEntityRenderer(MTileEntities.CHEST_TILE_ENTITY.get(),
                    dispatcher -> new PlatinumChestRenderer<ChestTileEntity>(dispatcher, PlatinumCore.CHEST_TEXTURE));
            ClientRegistry.bindTileEntityRenderer(MTileEntities.CHEST_TILE_ENTITY_1.get(),
                    dispatcher -> new PlatinumChestRenderer<ChestTileEntity1>(dispatcher, PlatinumCore.CHEST_TEXTURE_1));

            MIModelProperties.makeBow(MItems.AS.get());
        });
    }
}
