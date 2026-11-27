package com.hlpriver.platinum_crafting.registry;

import com.hlpriver.platinum_crafting.block.entity.ChestTileEntity;
import com.hlpriver.platinum_crafting.block.entity.ChestTileEntity1;
import com.hlpriver.platinum_crafting.block.entity.RecordLoaderTileEntity;
import com.hlpriver.platinum_crafting.core.PlatinumCore;
import net.minecraft.tileentity.TileEntityType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public class MTileEntities {
    public static final DeferredRegister<TileEntityType<?>> TILE_ENTITY = DeferredRegister.create(ForgeRegistries.TILE_ENTITIES, PlatinumCore.MOD_ID);

    public static final RegistryObject<TileEntityType<ChestTileEntity>> CHEST_TILE_ENTITY = TILE_ENTITY.register("chest_tile_entity",
            () -> TileEntityType.Builder.create(ChestTileEntity::new, MBlocks.PLATINUM_CHEST.get()).build(null));

    public static final RegistryObject<TileEntityType<ChestTileEntity1>> CHEST_TILE_ENTITY_1 = TILE_ENTITY.register("chest_tile_entity_1",
            () -> TileEntityType.Builder.create(ChestTileEntity1::new, MBlocks.PLATINUM_CHEST_1.get()).build(null));

    public static final RegistryObject<TileEntityType<RecordLoaderTileEntity>> RECORD_LOADER = TILE_ENTITY.register("record_loader",
            () -> TileEntityType.Builder.create(RecordLoaderTileEntity::new, MBlocks.PLATINUM_RECORD_LOADER.get()).build(null));

    public static void register(IEventBus eventBus) {
        TILE_ENTITY.register(eventBus);
    }
}