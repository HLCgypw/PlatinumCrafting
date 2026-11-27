package com.hlpriver.platinum_crafting.util;

import net.minecraft.server.MinecraftServer;
import net.minecraft.world.storage.FolderName;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Locale;

/**
 * File-system side of the record loader.
 *
 * <p>Recorded songs are always copied into
 * {@code <world save>/Platinum/<name>.ogg} before the disc is created, so the
 * world folder owns the audio and the disc only stores a relative path. That
 * keeps worlds portable: copy the save and the discs still work.</p>
 */
public final class RecordFiles {
    /** Folder created inside the world save. */
    public static final String FOLDER_NAME = "Platinum";
    public static final String OGG_EXTENSION = ".ogg";

    private RecordFiles() {
    }

    public static boolean hasOggExtension(String name) {
        return name != null && name.toLowerCase(Locale.ROOT).endsWith(OGG_EXTENSION);
    }

    /**
     * A file is usable when it is a non-empty {@code .ogg} with a valid Ogg
     * Vorbis stream header. Checking the magic bytes stops players from
     * renaming a random file to {@code .ogg} and breaking playback later.
     */
    public static boolean isValidOgg(File file) {
        if (file == null || !file.isFile() || file.length() <= 0L
                || !hasOggExtension(file.getName())) {
            return false;
        }
        try (InputStream stream = new FileInputStream(file)) {
            byte[] header = new byte[4];
            int read = 0;
            while (read < header.length) {
                int count = stream.read(header, read, header.length - read);
                if (count < 0) {
                    break;
                }
                read += count;
            }
            return read == 4
                    && header[0] == 'O' && header[1] == 'g' && header[2] == 'g' && header[3] == 'S';
        } catch (IOException exception) {
            return false;
        }
    }

    /** File name without the {@code .ogg} extension, used as the song title. */
    public static String baseName(File file) {
        String name = file.getName();
        int dot = name.lastIndexOf('.');
        if (dot > 0) {
            name = name.substring(0, dot);
        }
        return name;
    }

    /**
     * Strips path separators and characters Windows does not allow in a file
     * name, then guarantees the {@code .ogg} suffix.
     */
    public static String sanitizeFileName(String rawName) {
        String name = rawName == null ? "" : rawName;
        int slash = Math.max(name.lastIndexOf('/'), name.lastIndexOf('\\'));
        if (slash >= 0) {
            name = name.substring(slash + 1);
        }
        StringBuilder builder = new StringBuilder(name.length());
        for (int i = 0; i < name.length(); i++) {
            char c = name.charAt(i);
            if (c < 32 || "<>:\"/\\|?*".indexOf(c) >= 0) {
                builder.append('_');
            } else {
                builder.append(c);
            }
        }
        String cleaned = builder.toString().trim();
        if (cleaned.isEmpty()) {
            cleaned = "record";
        }
        if (!hasOggExtension(cleaned)) {
            cleaned = cleaned + OGG_EXTENSION;
        }
        return cleaned;
    }

    /**
     * The {@code Platinum} folder of the current world save. The folder is
     * created on first use.
     *
     * <p>{@code MinecraftServer#func_240776_a_(FolderName)} is the unmapped
     * (and therefore stable) name of "resolve a path inside this world save",
     * {@link FolderName#DOT} resolves to the save root. It exists on both the
     * integrated and the dedicated server.</p>
     */
    public static File platinumDirectory(MinecraftServer server) throws IOException {
        if (server == null) {
            throw new IOException("No server instance available");
        }
        File saveDirectory = server.func_240776_a_(FolderName.DOT).toFile();
        File directory = new File(saveDirectory, FOLDER_NAME);
        if (!directory.isDirectory() && !directory.mkdirs() && !directory.isDirectory()) {
            throw new IOException("Could not create " + directory.getAbsolutePath());
        }
        return directory;
    }

    /**
     * Copies {@code source} into the world's {@code Platinum} folder and
     * returns the copied file.
     *
     * <p>Copying a file that already lives there is a no-op instead of an
     * {@code IOException}. If another song already uses the same name the new
     * file gets a numeric suffix, otherwise the earlier disc would silently
     * start playing the new song.</p>
     */
    public static File copyToWorld(MinecraftServer server, File source) throws IOException {
        File directory = platinumDirectory(server);
        String requestedName = sanitizeFileName(source.getName());
        File target = new File(directory, requestedName);

        if (target.getCanonicalFile().equals(source.getCanonicalFile())) {
            return target;
        }

        // Same name and same size almost certainly means "the player records
        // the same song again", which should reuse the existing file.
        int counter = 0;
        while (target.exists() && target.length() != source.length() && counter < 1000) {
            counter++;
            target = new File(directory, withSuffix(requestedName, counter));
        }

        Files.copy(source.toPath(), target.toPath(), StandardCopyOption.REPLACE_EXISTING);
        return target;
    }

    /** {@code song.ogg} + 2 -&gt; {@code song_2.ogg}. */
    private static String withSuffix(String fileName, int counter) {
        int dot = fileName.lastIndexOf('.');
        if (dot <= 0) {
            return fileName + "_" + counter;
        }
        return fileName.substring(0, dot) + "_" + counter + fileName.substring(dot);
    }

    /** Path of {@code target} relative to the world save, using {@code /}. */
    public static String toWorldRelativePath(MinecraftServer server, File target) throws IOException {
        if (server == null) {
            throw new IOException("No server instance available");
        }
        Path saveDirectory = server.func_240776_a_(FolderName.DOT).toAbsolutePath().normalize();
        Path relative = saveDirectory.relativize(target.toPath().toAbsolutePath().normalize());
        return relative.toString().replace('\\', '/');
    }

    /** Resolves a path produced by {@link #toWorldRelativePath}. */
    public static File resolveWorldRelativePath(MinecraftServer server, String relative) throws IOException {
        if (server == null) {
            throw new IOException("No server instance available");
        }
        Path saveDirectory = server.func_240776_a_(FolderName.DOT).toAbsolutePath().normalize();
        Path resolved = saveDirectory.resolve(relative.replace('/', File.separatorChar)).normalize();
        return resolved.toFile();
    }
}
