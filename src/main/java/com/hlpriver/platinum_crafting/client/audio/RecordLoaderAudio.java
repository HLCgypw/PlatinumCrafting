package com.hlpriver.platinum_crafting.client.audio;

import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.OggAudioStream;
import net.minecraft.util.SoundCategory;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.FloatControl;
import javax.sound.sampled.SourceDataLine;
import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.nio.ByteBuffer;

/**
 * Plays an arbitrary {@code .ogg} file for the "播放试听" button.
 *
 * <p>Vanilla's sound engine can only play sounds that come from a resource
 * pack, so a file picked from disk cannot go through it. Instead the file is
 * decoded with Minecraft's own Vorbis decoder ({@link OggAudioStream}) and the
 * resulting PCM is written to a Java Sound {@link SourceDataLine}. Everything
 * happens on a daemon thread so neither decoding nor playback can stall the
 * render thread.</p>
 */
public final class RecordLoaderAudio {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final int CHUNK_BYTES = 8192;

    private static volatile Playback current;
    private static volatile String lastError;

    private RecordLoaderAudio() {
    }

    public static boolean isPlaying() {
        Playback playback = current;
        return playback != null && playback.running && !playback.cancelled;
    }

    public static String getPlayingName() {
        Playback playback = current;
        return playback == null ? "" : playback.name;
    }

    /** Returns and clears the last playback error, if any. */
    public static String consumeError() {
        String error = lastError;
        lastError = null;
        return error;
    }

    public static void play(String path, String name) {
        if (path == null || path.isEmpty()) {
            lastError = "empty path";
            return;
        }
        stop();
        Playback playback = new Playback(path, name == null ? "" : name);
        current = playback;
        Thread thread = new Thread(() -> run(playback), "Platinum record playback");
        thread.setDaemon(true);
        thread.start();
    }

    public static void stop() {
        Playback playback = current;
        if (playback == null) {
            return;
        }
        playback.cancelled = true;
        closeLine(playback);
    }

    private static void run(Playback playback) {
        SourceDataLine line = null;
        try {
            File file = new File(playback.path);
            if (!file.isFile()) {
                throw new IllegalStateException("File not found: " + playback.path);
            }

            try (InputStream inputStream = new BufferedInputStream(new FileInputStream(file));
                 OggAudioStream stream = new OggAudioStream(inputStream)) {
                AudioFormat format = stream.getAudioFormat();
                line = AudioSystem.getSourceDataLine(format);
                playback.line = line;
                line.open(format, 16384);
                applyVolume(line);
                line.start();

                byte[] chunk = new byte[CHUNK_BYTES];
                while (!playback.cancelled) {
                    ByteBuffer pcm = stream.readOggSoundWithCapacity(CHUNK_BYTES);
                    if (pcm == null || !pcm.hasRemaining()) {
                        break;
                    }
                    int length = Math.min(pcm.remaining(), chunk.length);
                    pcm.get(chunk, 0, length);
                    if (length <= 0 || playback.cancelled) {
                        break;
                    }
                    line.write(chunk, 0, length);
                }
                if (!playback.cancelled) {
                    line.drain();
                }
            }
        } catch (Throwable throwable) {
            if (!playback.cancelled) {
                LOGGER.error("Could not play {}", playback.path, throwable);
                lastError = throwable.getClass().getSimpleName()
                        + (throwable.getMessage() == null ? "" : ": " + throwable.getMessage());
            }
        } finally {
            playback.running = false;
            closeLine(playback);
            if (current == playback) {
                current = null;
            }
        }
    }

    /**
     * Follows the vanilla music slider (records category times master), so the
     * preview is not louder than the rest of the game.
     */
    private static void applyVolume(SourceDataLine line) {
        try {
            Minecraft minecraft = Minecraft.getInstance();
            if (minecraft == null || minecraft.gameSettings == null) {
                return;
            }
            float master = minecraft.gameSettings.getSoundLevel(SoundCategory.MASTER);
            float records = minecraft.gameSettings.getSoundLevel(SoundCategory.RECORDS);
            float volume = Math.max(0.0F, Math.min(1.0F, master * records));
            FloatControl gain = (FloatControl) line.getControl(FloatControl.Type.MASTER_GAIN);
            float decibels = volume <= 0.0001F
                    ? gain.getMinimum()
                    : (float) (20.0D * Math.log10(volume));
            decibels = Math.max(gain.getMinimum(), Math.min(gain.getMaximum(), decibels));
            gain.setValue(decibels);
        } catch (Throwable ignored) {
            // Some mixers have no MASTER_GAIN control; playing at default volume
            // is perfectly acceptable.
        }
    }

    private static void closeLine(Playback playback) {
        SourceDataLine line = playback.line;
        playback.line = null;
        if (line == null) {
            return;
        }
        try {
            line.stop();
            line.flush();
            line.close();
        } catch (Throwable ignored) {
            // Closing a line that was never opened or already closed is fine.
        }
    }

    private static final class Playback {
        private final String path;
        private final String name;
        private volatile boolean cancelled;
        private volatile boolean running = true;
        private volatile SourceDataLine line;

        private Playback(String path, String name) {
            this.path = path;
            this.name = name;
        }
    }
}
