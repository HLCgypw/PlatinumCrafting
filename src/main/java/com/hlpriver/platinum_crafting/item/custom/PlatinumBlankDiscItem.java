package com.hlpriver.platinum_crafting.item.custom;

import com.hlpriver.platinum_crafting.registry.MSoundEvents;
import com.hlpriver.platinum_crafting.util.PlatinumDiscs;
import com.hlpriver.platinum_crafting.world.JukeboxRecordTracker;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.JukeboxBlock;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUseContext;
import net.minecraft.item.MusicDiscItem;
import net.minecraft.stats.Stats;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;

import javax.annotation.Nullable;
import java.util.List;

/**
 * The blank platinum disc.
 *
 * <p>A single item covers both the blank disc and every recorded song: the
 * machine writes {@code Recorded/RecordName/RecordFile/...} into the stack's
 * NBT (see {@link PlatinumDiscs}) and this item presents that data as a name,
 * a glint and a tooltip.</p>
 *
 * <p>It extends {@link MusicDiscItem} so vanilla jukeboxes accept the finished
 * disc. Insertion is overridden because the vanilla implementation would play
 * the placeholder {@code SoundEvent}; the mod instead hands the stored ogg
 * path to {@link JukeboxRecordTracker}, which lets nearby clients play the
 * actual recording. Ejecting and breaking the jukebox stay pure vanilla.</p>
 */
public class PlatinumBlankDiscItem extends MusicDiscItem {

    public PlatinumBlankDiscItem(Properties properties) {
        // The comparator value is irrelevant for us but must be in 0..15; the
        // sound supplier is only a placeholder required by MusicDiscItem.
        super(1, () -> MSoundEvents.RECORD_SILENT.get(), properties);
    }

    /**
     * Vanilla insertion path, minus the placeholder record sound. Only a
     * recorded platinum disc can be inserted; a blank one just passes, so the
     * jukebox does nothing with it.
     */
    @Override
    public ActionResultType onItemUse(ItemUseContext context) {
        World world = context.getWorld();
        BlockPos pos = context.getPos();
        BlockState state = world.getBlockState(pos);
        ItemStack stack = context.getItem();
        if (!state.matchesBlock(Blocks.JUKEBOX)
                || state.get(JukeboxBlock.HAS_RECORD)
                || !PlatinumDiscs.isRecordedPlatinumDisc(stack)) {
            return ActionResultType.PASS;
        }

        if (!world.isRemote) {
            ((JukeboxBlock) Blocks.JUKEBOX).insertRecord(world, pos, state, stack);
            if (world instanceof ServerWorld) {
                // Resolve the file and tell nearby clients to play it.
                JukeboxRecordTracker.start((ServerWorld) world, pos, stack);
            }
            stack.shrink(1);
            PlayerEntity player = context.getPlayer();
            if (player != null) {
                player.addStat(Stats.PLAY_RECORD);
            }
        }
        return ActionResultType.func_233537_a_(world.isRemote);
    }

    @Override
    public ITextComponent getDisplayName(ItemStack stack) {
        if (PlatinumDiscs.isRecorded(stack)) {
            String name = PlatinumDiscs.getRecordName(stack);
            if (!name.isEmpty()) {
                return new StringTextComponent(name).mergeStyle(TextFormatting.AQUA);
            }
        }
        return super.getDisplayName(stack);
    }

    /** Recorded discs get the enchantment glint so they stand out from blanks. */
    @Override
    public boolean hasEffect(ItemStack stack) {
        return PlatinumDiscs.isRecorded(stack);
    }

    @Override
    public void addInformation(ItemStack stack, @Nullable World worldIn,
                               List<ITextComponent> tooltip, ITooltipFlag flagIn) {
        if (PlatinumDiscs.isRecorded(stack)) {
            String name = PlatinumDiscs.getRecordName(stack);
            if (!name.isEmpty()) {
                tooltip.add(new TranslationTextComponent(
                        "item.platinum_crafting.platinum_blank_disc.recorded", name)
                        .mergeStyle(TextFormatting.GRAY));
            }
            String file = PlatinumDiscs.getRecordedFile(stack);
            if (!file.isEmpty()) {
                tooltip.add(new TranslationTextComponent(
                        "item.platinum_crafting.platinum_blank_disc.file", file)
                        .mergeStyle(TextFormatting.DARK_GRAY));
            }
        } else {
            tooltip.add(new TranslationTextComponent(
                    "item.platinum_crafting.platinum_blank_disc.desc")
                    .mergeStyle(TextFormatting.GRAY));
        }
    }
}
