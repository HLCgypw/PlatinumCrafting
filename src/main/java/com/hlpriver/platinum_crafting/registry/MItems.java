package com.hlpriver.platinum_crafting.registry;

import com.hlpriver.platinum_crafting.core.PlatinumCore;
import com.hlpriver.platinum_crafting.item.custom.ASItem;
import com.hlpriver.platinum_crafting.item.custom.ChestItem;
import com.hlpriver.platinum_crafting.item.custom.PaintingItem;
import com.hlpriver.platinum_crafting.item.custom.PlatinumBlankDiscItem;
import com.hlpriver.platinum_crafting.item.itemgroup.MItemGroup;
import net.minecraft.item.Item;
import net.minecraft.item.MusicDiscItem;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public class MItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, PlatinumCore.MOD_ID);

    public static final RegistryObject<Item> PLATINUM_INGOT = ITEMS.register("platinum_ingot",
            () -> new Item(new Item.Properties().group(MItemGroup.PLATINUM_TAB_ONE)));
    public static final RegistryObject<Item> PLATINUM_NUGGET = ITEMS.register("platinum_nugget",
            () -> new Item(new Item.Properties().group(MItemGroup.PLATINUM_TAB_ONE)));

    public static final RegistryObject<Item> PLATINUM_DISC = ITEMS.register("platinum_disc",
            () -> new MusicDiscItem(1, MSoundEvents.MADEAR,
                    new Item.Properties().group(MItemGroup.PLATINUM_TAB_ONE).maxStackSize(1)));
    public static final RegistryObject<Item> PLATINUM_DISC_1 = ITEMS.register("platinum_disc_1",
            () -> new MusicDiscItem(1, MSoundEvents.YIYONGJUN_JINXIQU,
                    new Item.Properties().group(MItemGroup.PLATINUM_TAB_ONE).maxStackSize(1)));

    /**
     * Blank disc used by the record loader. The recorded version is the same
     * item with NBT written by the machine.
     */
    public static final RegistryObject<Item> PLATINUM_BLANK_DISC = ITEMS.register("platinum_blank_disc",
            () -> new PlatinumBlankDiscItem(new Item.Properties()
                    .group(MItemGroup.PLATINUM_TAB_ONE)
                    .maxStackSize(1)));

    public static final RegistryObject<Item> FIRST_PAINTING = ITEMS.register("first_painting",
            () -> new PaintingItem(MPaintingType.FIRST, new Item.Properties().group(MItemGroup.PLATINUM_TAB_ONE)));

    public static final RegistryObject<Item> AS = ITEMS.register("aqua_simulacra", () ->
            new ASItem(new Item.Properties()
                    .group(MItemGroup.PLATINUM_TAB_ONE)
                    .maxStackSize(1)
                    .maxDamage(500)));

    public static final RegistryObject<Item> C_C = ITEMS.register("convince_chest", () ->
            new ChestItem(new Item.Properties().group(MItemGroup.PLATINUM_TAB_ONE).maxStackSize(1)));

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}