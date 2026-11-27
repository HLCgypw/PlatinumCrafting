package com.hlpriver.platinum_crafting.client;

import com.hlpriver.platinum_crafting.util.RecordFiles;
import net.minecraft.client.Minecraft;
import net.minecraft.util.text.TranslationTextComponent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.system.Platform;

import java.awt.FileDialog;
import java.awt.Frame;
import java.awt.GraphicsEnvironment;
import java.io.File;
import java.lang.reflect.Field;
import java.util.function.Consumer;

/**
 * Opens the operating system's own "open file" window.
 *
 * <p>On Windows a native {@code GetOpenFileNameW} dialog is used (see
 * {@link Win32FileDialog}). Besides looking exactly like the Explorer dialog,
 * this avoids AWT entirely: Minecraft forces {@code java.awt.headless=true},
 * and after undoing that flag JDK 8's {@code WToolkit.getScreenInsets} can
 * crash the JVM on Windows 11. Other operating systems keep the AWT dialog
 * with the headless workaround.</p>
 *
 * <p>The dialog blocks its thread, so it is opened from a short lived daemon
 * thread; the game keeps rendering meanwhile and the chosen path is handed
 * back on the client thread.</p>
 */
public final class RecordFileDialog {
    private static final Logger LOGGER = LogManager.getLogger();

    private static volatile boolean open;
    private static volatile String lastDirectory;

    private RecordFileDialog() {
    }

    public static boolean isOpen() {
        return open;
    }

    /**
     * @param onFileChosen called on the client thread with an absolute path
     * @param onFailure    called on the client thread when the dialog cannot be
     *                     shown (for example on a headless JVM)
     */
    public static void open(Consumer<String> onFileChosen, Consumer<Throwable> onFailure) {
        if (open) {
            return;
        }
        open = true;

        Thread thread = new Thread(() -> {
            try {
                String selectedPath = chooseFile();
                if (selectedPath != null && !selectedPath.isEmpty()) {
                    File selected = new File(selectedPath);
                    File parent = selected.getParentFile();
                    if (parent != null && parent.isDirectory()) {
                        lastDirectory = parent.getAbsolutePath();
                    }
                    String absolutePath = selected.getAbsolutePath();
                    Minecraft.getInstance().execute(() -> onFileChosen.accept(absolutePath));
                }
            } catch (Throwable throwable) {
                LOGGER.error("Could not open the native file dialog", throwable);
                try {
                    Minecraft.getInstance().execute(() -> onFailure.accept(throwable));
                } catch (Throwable ignored) {
                    // The game is already shutting down.
                }
            } finally {
                open = false;
            }
        }, "Platinum record file dialog");
        thread.setDaemon(true);
        thread.start();
    }

    /** @return the chosen absolute path, or {@code null} when cancelled */
    private static String chooseFile() throws Exception {
        String title = new TranslationTextComponent(
                "gui.platinum_crafting.record_loader.dialog_title").getString();
        if (Platform.get() == Platform.WINDOWS) {
            String oggFilter = new TranslationTextComponent(
                    "gui.platinum_crafting.record_loader.dialog_filter.ogg").getString();
            String allFilesFilter = new TranslationTextComponent(
                    "gui.platinum_crafting.record_loader.dialog_filter.all").getString();
            return Win32FileDialog.show(title, lastDirectory, oggFilter, allFilesFilter);
        }
        return showAwtDialog(title);
    }

    /** Non-Windows fallback. */
    private static String showAwtDialog(String title) throws Exception {
        prepareAwt();
        if (GraphicsEnvironment.isHeadless()) {
            throw new IllegalStateException("AWT is still headless");
        }

        FileDialog dialog = new FileDialog((Frame) null, title, FileDialog.LOAD);
        dialog.setAlwaysOnTop(true);
        dialog.setMultipleMode(false);
        dialog.setFilenameFilter((dir, name) -> RecordFiles.hasOggExtension(name));
        dialog.setFile("*.ogg");
        if (lastDirectory != null) {
            dialog.setDirectory(lastDirectory);
        }

        // Blocks this thread until the player closes the dialog.
        dialog.setVisible(true);

        String directory = dialog.getDirectory();
        String fileName = dialog.getFile();
        dialog.dispose();

        if (fileName == null || fileName.isEmpty()) {
            return null;
        }
        return new File(directory, fileName).getAbsolutePath();
    }

    /**
     * Undoes the headless flag Minecraft forces on the JVM. On Java 8 the
     * {@code headless} field of {@link GraphicsEnvironment} caches the value
     * from the system property, so setting the property alone is not enough
     * once the class has been touched.
     */
    private static void prepareAwt() {
        System.setProperty("java.awt.headless", "false");
        try {
            Field headless = GraphicsEnvironment.class.getDeclaredField("headless");
            headless.setAccessible(true);
            headless.set(null, Boolean.FALSE);
        } catch (Throwable ignored) {
            // The field is private API; the property above still works when AWT
            // has not been initialised yet.
        }
    }
}
