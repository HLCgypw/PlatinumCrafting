package com.hlpriver.platinum_crafting.registry;

import com.hlpriver.platinum_crafting.core.PlatinumCore;
import com.hlpriver.platinum_crafting.item.itemgroup.MItemGroup;
import com.hlpriver.platinum_crafting.item.tool.MItemTier;
import net.minecraft.item.*;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public class MToolKinds {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, PlatinumCore.MOD_ID);

    public static final RegistryObject<ToolItem> PLATINUM_AXE = ITEMS.register("platinum_axe",
            () -> new AxeItem(MItemTier.PLATINUM, 8.0F, -3.6F, new Item.Properties().group(MItemGroup.PLATINUM_TAB_ONE)));

    public static final RegistryObject<ToolItem> PLATINUM_PICKAXE = ITEMS.register("platinum_pickaxe",
            () -> new PickaxeItem(MItemTier.PLATINUM, 4, -2.6F, new Item.Properties().group(MItemGroup.PLATINUM_TAB_ONE)));

    public static final RegistryObject<ToolItem> PLATINUM_HOE = ITEMS.register("platinum_hoe",
            () -> new HoeItem(MItemTier.PLATINUM, 2, -0.5F, new Item.Properties().group(MItemGroup.PLATINUM_TAB_ONE)));

    public static final RegistryObject<ToolItem> PLATINUM_SHOVEL = ITEMS.register("platinum_shovel",
            () -> new ShovelItem(MItemTier.PLATINUM, 3.0F, -1.3F, new Item.Properties().group(MItemGroup.PLATINUM_TAB_ONE)));

    public static final RegistryObject<SwordItem> PLATINUM_SWORD = ITEMS.register("platinum_sword",
            () -> new SwordItem(MItemTier.PLATINUM, 1, 6.0F, new Item.Properties().group(MItemGroup.PLATINUM_TAB_ONE)));

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}