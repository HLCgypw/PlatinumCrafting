package com.hlpriver.platinum_crafting.util;

import com.hlpriver.platinum_crafting.registry.MItems;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.MusicDiscItem;
import net.minecraft.nbt.CompoundNBT;

/**
 * NBT layout of a recorded platinum disc.
 *
 * <p>A blank disc becomes a recorded disc purely through item NBT, which keeps
 * the item registry small and means a single item id can carry an unlimited
 * number of custom songs. The tags are deliberately simple strings/numbers so
 * data packs and other mods can read them.</p>
 */
public final class PlatinumDiscs {
    /** {@code 1b} when this stack has been recorded. */
    public static final String TAG_RECORDED = "Recorded";
    /** Display name of the song (the original file name without extension). */
    public static final String TAG_NAME = "RecordName";
    /** Path relative to the world save, e.g. {@code Platinum/song.ogg}. */
    public static final String TAG_FILE = "RecordFile";
    /** Absolute path the player originally picked (kept for reference). */
    public static final String TAG_SOURCE = "RecordSource";
    /** File size in bytes. */
    public static final String TAG_SIZE = "RecordSize";
    /** Wall clock time the disc was recorded. */
    public static final String TAG_TIME = "RecordTime";

    private PlatinumDiscs() {
    }

    /**
     * True for our own recorded discs and for any vanilla/modded music disc:
     * both are "already recorded" from the machine's point of view.
     *
     * <p>The blank platinum disc is itself a {@code MusicDiscItem} (so vanilla
     * jukeboxes accept the finished record), therefore the item identity has to
     * be checked before the generic music-disc rule.</p>
     */
    public static boolean isRecorded(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        if (stack.getItem() == MItems.PLATINUM_BLANK_DISC.get()) {
            CompoundNBT tag = stack.getTag();
            return tag != null && tag.getBoolean(TAG_RECORDED);
        }
        return stack.getItem() instanceof MusicDiscItem;
    }

    /** True only for a platinum disc that carries our recording data. */
    public static boolean isRecordedPlatinumDisc(ItemStack stack) {
        return !stack.isEmpty()
                && stack.getItem() == MItems.PLATINUM_BLANK_DISC.get()
                && isRecorded(stack);
    }

    /** True for an untouched blank platinum disc. */
    public static boolean isBlankDisc(ItemStack stack) {
        return !stack.isEmpty()
                && stack.getItem() == MItems.PLATINUM_BLANK_DISC.get()
                && !isRecorded(stack);
    }

    public static String getRecordName(ItemStack stack) {
        CompoundNBT tag = stack.getTag();
        return tag == null ? "" : tag.getString(TAG_NAME);
    }

    public static String getRecordedFile(ItemStack stack) {
        CompoundNBT tag = stack.getTag();
        return tag == null ? "" : tag.getString(TAG_FILE);
    }

    public static String getRecordedSource(ItemStack stack) {
        CompoundNBT tag = stack.getTag();
        return tag == null ? "" : tag.getString(TAG_SOURCE);
    }

    public static long getRecordedSize(ItemStack stack) {
        CompoundNBT tag = stack.getTag();
        return tag == null ? 0L : tag.getLong(TAG_SIZE);
    }

    /**
     * Builds the finished disc.
     *
     * @param item         the blank disc item
     * @param name         song name shown as the item name
     * @param relativeFile {@code Platinum/xxx.ogg}, relative to the world save
     * @param sourcePath   absolute path the player picked
     * @param size         file size in bytes
     */
    public static ItemStack createRecordedDisc(Item item, String name, String relativeFile,
                                               String sourcePath, long size) {
        ItemStack stack = new ItemStack(item);
        CompoundNBT tag = stack.getOrCreateTag();
        tag.putBoolean(TAG_RECORDED, true);
        tag.putString(TAG_NAME, name);
        tag.putString(TAG_FILE, relativeFile);
        tag.putString(TAG_SOURCE, sourcePath);
        tag.putLong(TAG_SIZE, size);
        tag.putLong(TAG_TIME, System.currentTimeMillis());
        return stack;
    }
}
