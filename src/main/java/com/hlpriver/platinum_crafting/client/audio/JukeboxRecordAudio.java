package com.hlpriver.platinum_crafting.client.audio;

import net.minecraft.client.Minecraft;
import net.minecraft.util.RegistryKey;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.world.World;

/**
 * Client side of the vanilla jukebox integration.
 *
 * <p>The server sends {@link #play} when a recorded disc is inserted and
 * {@link #stop} when it is taken out or the jukebox is broken. The actual
 * decoding/playback is the same {@link RecordLoaderAudio} used by the record
 * loader's preview button, so no AWT/vanilla sound resources are involved.</p>
 */
public final class JukeboxRecordAudio {
    /** Maximum distance at which the recorded music keeps playing. */
    private static final double MAX_DISTANCE_SQ = 64.0D * 64.0D;

    private static BlockPos activePos;
    private static RegistryKey<World> activeDimension;

    private JukeboxRecordAudio() {
    }

    public static void play(BlockPos pos, String path, String name) {
        if (path == null || path.isEmpty()) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        activePos = pos;
        activeDimension = minecraft.world == null ? null : minecraft.world.getDimensionKey();
        RecordLoaderAudio.play(path, name);
        showNowPlaying(name);
    }

    public static void stop(BlockPos pos) {
        if (activePos == null || !activePos.equals(pos)) {
            return;
        }
        clear();
    }

    /**
     * Stops the audio when the player leaves the area or changes dimension.
     * The jukebox block state is intentionally not checked here: the play
     * packet can arrive before the block update that sets {@code HAS_RECORD},
     * and the server already sends an explicit stop packet.
     */
    public static void tick() {
        if (activePos == null) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.world == null || minecraft.player == null
                || activeDimension == null
                || !activeDimension.equals(minecraft.world.getDimensionKey())) {
            clear();
            return;
        }
        if (minecraft.player.getDistanceSq(activePos.getX() + 0.5D, activePos.getY() + 0.5D,
                activePos.getZ() + 0.5D) > MAX_DISTANCE_SQ) {
            clear();
        }
    }

    private static void clear() {
        RecordLoaderAudio.stop();
        activePos = null;
        activeDimension = null;
    }

    /** Mirrors vanilla's "Now Playing" toast. */
    private static void showNowPlaying(String name) {
        try {
            String title = name == null || name.isEmpty() ? "record" : name;
            Minecraft.getInstance().ingameGUI.func_238451_a_(new StringTextComponent(title));
        } catch (Throwable ignored) {
            // Purely cosmetic.
        }
    }
}
