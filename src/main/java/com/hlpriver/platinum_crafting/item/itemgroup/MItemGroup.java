package com.hlpriver.platinum_crafting.item.itemgroup;

import com.hlpriver.platinum_crafting.registry.MItems;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;

public class MItemGroup {
    public static final ItemGroup PLATINUM_TAB_ONE = new ItemGroup("platinum_tab_one") {
        @Override
        public ItemStack createIcon() {
            return new ItemStack(MItems.PLATINUM_INGOT.get());
        }
    };
}