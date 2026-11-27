package com.hlpriver.platinum_crafting.registry;

import com.hlpriver.platinum_crafting.block.custom.ChestBlock;
import com.hlpriver.platinum_crafting.block.custom.ChestBlock1;
import com.hlpriver.platinum_crafting.block.custom.FlagChina;
import com.hlpriver.platinum_crafting.block.custom.Lsitting;
import com.hlpriver.platinum_crafting.block.custom.RecordLoaderBlock;
import com.hlpriver.platinum_crafting.client.ClientChestItems;
import com.hlpriver.platinum_crafting.core.PlatinumCore;
import com.hlpriver.platinum_crafting.item.itemgroup.MItemGroup;
import net.minecraft.block.*;
import net.minecraft.block.material.Material;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.ToolType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.function.Supplier;

public class MBlocks {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, PlatinumCore.MOD_ID);

    public static final RegistryObject<Block> PLATINUM_BLOCK = registryBlock("platinum_block",
            () -> new Block(AbstractBlock.Properties.create(Material.IRON)
                    .harvestLevel(3).harvestTool(ToolType.PICKAXE).setRequiresTool()
                    .hardnessAndResistance(10.0f, 29.5f).sound(SoundType.NETHERITE)));

    public static final RegistryObject<Block> PLATINUM_STAIRS = registryBlock("platinum_stairs",
            () -> new StairsBlock(() -> PLATINUM_BLOCK.get().getDefaultState(),
                    AbstractBlock.Properties.create(Material.IRON).harvestLevel(3).harvestTool(ToolType.PICKAXE)
                            .setRequiresTool().hardnessAndResistance(10.0f, 29.5f).sound(SoundType.NETHERITE)));

    public static final RegistryObject<Block> PLATINUM_FENCE = registryBlock("platinum_fence",
            () -> new FenceBlock(AbstractBlock.Properties.create(Material.IRON).harvestLevel(3)
                    .harvestTool(ToolType.PICKAXE).setRequiresTool().hardnessAndResistance(10.0f, 29.5f)
                    .sound(SoundType.NETHERITE)));

    public static final RegistryObject<Block> PLATINUM_FENCE_GATE = registryBlock("platinum_fence_gate",
            () -> new FenceGateBlock(AbstractBlock.Properties.create(Material.IRON).harvestLevel(3)
                    .harvestTool(ToolType.PICKAXE).setRequiresTool().hardnessAndResistance(10.0f, 29.5f)
                    .sound(SoundType.NETHERITE)));

    public static final RegistryObject<Block> PLATINUM_SLAB = registryBlock("platinum_slab",
            () -> new SlabBlock(AbstractBlock.Properties.create(Material.IRON).harvestLevel(3)
                    .harvestTool(ToolType.PICKAXE).setRequiresTool().hardnessAndResistance(10.0f, 29.5f)
                    .sound(SoundType.NETHERITE)));

    public static final RegistryObject<Block> PLATINUM_BUTTON = registryBlock("platinum_button",
            () -> new StoneButtonBlock(AbstractBlock.Properties.create(Material.IRON).harvestLevel(3)
                    .harvestTool(ToolType.PICKAXE).setRequiresTool().hardnessAndResistance(10.0f, 29.5f)
                    .doesNotBlockMovement()));

    public static final RegistryObject<Block> PLATINUM_PRESSURE_PLATE = registryBlock("platinum_pressure_plate",
            () -> new PressurePlateBlock(PressurePlateBlock.Sensitivity.EVERYTHING,
                    AbstractBlock.Properties.create(Material.IRON).harvestLevel(3).harvestTool(ToolType.PICKAXE)
                            .setRequiresTool().hardnessAndResistance(10.0f, 29.5f)));

    public static final RegistryObject<Block> PLATINUM_DOOR = registryBlock("platinum_door",
            () -> new DoorBlock(AbstractBlock.Properties.create(Material.IRON).harvestLevel(3)
                    .harvestTool(ToolType.PICKAXE).setRequiresTool().hardnessAndResistance(10.0f, 29.5f).notSolid()));

    public static final RegistryObject<Block> PLATINUM_TRAPDOOR = registryBlock("platinum_trapdoor",
            () -> new TrapDoorBlock(AbstractBlock.Properties.create(Material.IRON).harvestLevel(3)
                    .harvestTool(ToolType.PICKAXE).setRequiresTool().hardnessAndResistance(10.0f, 29.5f).notSolid()));

    public static final RegistryObject<Block> PLATINUM_ORE = registryBlock("platinum_ore",
            () -> new Block(AbstractBlock.Properties.create(Material.ROCK).harvestLevel(1)
                    .harvestTool(ToolType.PICKAXE).setRequiresTool().hardnessAndResistance(7.0f, 22.5f)));

    public static final RegistryObject<Block> PLATINUM_CHEST = registryBlock("platinum_chest",
            () -> new ChestBlock(AbstractBlock.Properties.create(Material.IRON).harvestLevel(2)
                    .harvestTool(ToolType.PICKAXE).setRequiresTool().hardnessAndResistance(10.0f, 29.5f)
                    .notSolid()), () -> chestItemProperties(PlatinumCore.CHEST_TEXTURE));

    public static final RegistryObject<Block> PLATINUM_CHEST_1 = registryBlock("platinum_chest_1",
            () -> new ChestBlock1(AbstractBlock.Properties.create(Material.IRON).harvestLevel(2)
                    .harvestTool(ToolType.PICKAXE).setRequiresTool().hardnessAndResistance(10.0f, 29.5f)
                    .notSolid()), () -> chestItemProperties(PlatinumCore.CHEST_TEXTURE_1));

    /**
     * Platinum record loader: the block that opens the recording GUI. Its
     * texture is the existing {@code platinum_chest.png} block texture.
     */
    public static final RegistryObject<Block> PLATINUM_RECORD_LOADER = registryBlock("platinum_record_loader",
            () -> new RecordLoaderBlock(AbstractBlock.Properties.create(Material.IRON).harvestLevel(2)
                    .harvestTool(ToolType.PICKAXE).setRequiresTool().hardnessAndResistance(8.0f, 24.0f)
                    .sound(SoundType.NETHERITE)));

    public static final RegistryObject<Block> LSITTING = registryBlock("lsitting",
            () -> new Lsitting(AbstractBlock.Properties.create(Material.IRON).harvestLevel(2)
                    .harvestTool(ToolType.PICKAXE).setRequiresTool().hardnessAndResistance(10.0f, 29.5f)
                    .sound(SoundType.NETHERITE).notSolid()));

    public static final RegistryObject<Block> FLAG_CHINA = registryBlock("flag_china",
            () -> new FlagChina(AbstractBlock.Properties.create(Material.IRON).harvestLevel(2)
                    .harvestTool(ToolType.PICKAXE).setRequiresTool().hardnessAndResistance(10.0f, 29.5f)
                    .sound(SoundType.NETHERITE).notSolid()));

    private static <T extends Block> RegistryObject<T> registryBlock(String name, Supplier<T> block) {
        return registryBlock(name, block, () -> new Item.Properties().group(MItemGroup.PLATINUM_TAB_ONE));
    }

    private static <T extends Block> RegistryObject<T> registryBlock(String name, Supplier<T> block,
                                                                     Supplier<Item.Properties> itemProperties) {
        RegistryObject<T> tRegistryObject = BLOCKS.register(name, block);
        MItems.ITEMS.register(name, () -> new BlockItem(tRegistryObject.get(), itemProperties.get()));
        return tRegistryObject;
    }

    /**
     * Chest items need a custom item renderer because their block model is
     * empty. {@link DistExecutor} keeps the client-only renderer out of the
     * dedicated server.
     */
    private static Item.Properties chestItemProperties(ResourceLocation texture) {
        Item.Properties properties = new Item.Properties().group(MItemGroup.PLATINUM_TAB_ONE);
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientChestItems.applyItemRenderer(properties, texture));
        return properties;
    }

    public static void register(IEventBus eventBus) {
        BLOCKS.register(eventBus);
    }
}