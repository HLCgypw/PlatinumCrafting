package com.hlpriver.platinum_crafting.core;

import com.hlpriver.platinum_crafting.registry.MArmorKinds;
import com.hlpriver.platinum_crafting.registry.MBlocks;
import com.hlpriver.platinum_crafting.registry.MContainers;
import com.hlpriver.platinum_crafting.registry.MEntityTypes;
import com.hlpriver.platinum_crafting.registry.MItems;
import com.hlpriver.platinum_crafting.registry.MPaintingType;
import com.hlpriver.platinum_crafting.registry.MSoundEvents;
import com.hlpriver.platinum_crafting.registry.MTileEntities;
import com.hlpriver.platinum_crafting.registry.MToolKinds;
import com.hlpriver.platinum_crafting.network.MNetwork;
import com.hlpriver.platinum_crafting.world.structure.MStructures;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.InterModComms;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.event.lifecycle.InterModEnqueueEvent;
import net.minecraftforge.fml.event.lifecycle.InterModProcessEvent;
import net.minecraftforge.fml.event.server.FMLServerStartingEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.stream.Collectors;

@Mod(PlatinumCore.MOD_ID)
public class PlatinumCore {
    private static final Logger LOGGER = LogManager.getLogger();
    public static final String MOD_ID = "platinum_crafting";

    /**
     * The entity texture used by both platinum chests. Keeping the vanilla
     * 64 x 64 chest layout lets us reuse vanilla's chest geometry unchanged.
     */
    public static final ResourceLocation CHEST_TEXTURE =
            new ResourceLocation(MOD_ID, "textures/entity/chest/normal.png");

    /**
     * Texture for {@code platinum_chest_1}. It currently shares the same
     * 64 x 64 chest sheet; point this at a dedicated texture when one exists.
     */
    public static final ResourceLocation CHEST_TEXTURE_1 =
            new ResourceLocation(MOD_ID, "textures/entity/chest/normal.png");

    public PlatinumCore() {
        IEventBus eventBus = FMLJavaModLoadingContext.get().getModEventBus();

        MSoundEvents.register(eventBus);
        MItems.register(eventBus);
        MBlocks.register(eventBus);
        MToolKinds.register(eventBus);
        MArmorKinds.register(eventBus);
        MTileEntities.register(eventBus);
        MStructures.register(eventBus);
        MPaintingType.PAINTING_TYPES.register(eventBus);
        MContainers.register(eventBus);
        MEntityTypes.ENTITY_TYPES.register(eventBus);

        // Record loader networking (client to server actions, server to client
        // state and playback requests).
        MNetwork.register();

        eventBus.addListener(this::setup);
        eventBus.addListener(this::enqueueIMC);
        eventBus.addListener(this::processIMC);

        MinecraftForge.EVENT_BUS.register(this);
    }

    private void setup(final FMLCommonSetupEvent event) {
        LOGGER.info("HELLO FROM PREINIT");
        LOGGER.info("DIRT BLOCK >> {}", Blocks.DIRT.getRegistryName());
        event.enqueueWork(MStructures::setupStructure);
    }

    private void enqueueIMC(final InterModEnqueueEvent event) {
        InterModComms.sendTo(PlatinumCore.MOD_ID, "helloworld", () -> {
            LOGGER.info("Hello world from the MDK");
            return "Hello world";
        });
    }

    private void processIMC(final InterModProcessEvent event) {
        LOGGER.info("Got IMC {}", event.getIMCStream().
                map(m -> m.getMessageSupplier().get()).
                collect(Collectors.toList()));
    }

    @SubscribeEvent
    public void onServerStarting(FMLServerStartingEvent event) {
        LOGGER.info("HELLO from server starting");
    }

    @Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD)
    public static class RegistryEvents {
        @SubscribeEvent
        public static void onBlocksRegistry(final RegistryEvent.Register<Block> blockRegistryEvent) {
            LOGGER.info("HELLO from Register Block");
        }
    }
}