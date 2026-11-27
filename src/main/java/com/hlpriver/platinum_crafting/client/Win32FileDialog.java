package com.hlpriver.platinum_crafting.client;

import com.sun.jna.Memory;
import com.sun.jna.Native;
import com.sun.jna.Pointer;
import com.sun.jna.Structure;
import com.sun.jna.win32.StdCallLibrary;
import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFWNativeWin32;

import java.util.Arrays;
import java.util.List;

/**
 * The real Windows "open file" dialog ({@code comdlg32!GetOpenFileNameW}),
 * called through JNA.
 *
 * <p>Minecraft forces {@code java.awt.headless=true} at startup. Flipping the
 * flag and using AWT works on some machines, but JDK 8's
 * {@code WToolkit.getScreenInsets} can crash the whole JVM on Windows 11, so
 * the Windows build of the dialog no longer touches AWT at all. The native
 * dialog looks exactly like the Explorer dialog the player expects and does
 * not depend on the JVM's headless state.</p>
 */
public final class Win32FileDialog {
    private static final int OFN_HIDEREADONLY = 0x00000004;
    private static final int OFN_NOCHANGEDIR = 0x00000008;
    private static final int OFN_PATHMUSTEXIST = 0x00000800;
    private static final int OFN_FILEMUSTEXIST = 0x00001000;
    private static final int OFN_EXPLORER = 0x00080000;
    private static final int MAX_FILE_LENGTH = 32768;
    private static final int MAX_FILTER_LENGTH = 1024;
    private static final int MAX_TITLE_LENGTH = 512;
    private static final int MAX_DIRECTORY_LENGTH = 1024;

    private Win32FileDialog() {
    }

    /**
     * Shows the dialog and blocks until the player picks a file or cancels.
     *
     * @return the absolute path of the chosen file, or {@code null} when the
     * dialog was cancelled
     */
    public static String show(String title, String initialDirectory,
                              String oggFilterLabel, String allFilesFilterLabel) {
        OPENFILENAME ofn = new OPENFILENAME();
        ofn.lStructSize = ofn.size();

        Memory filter = new Memory(MAX_FILTER_LENGTH);
        filter.clear();
        filter.setWideString(0, oggFilterLabel + " (*.ogg)\0*.ogg\0"
                + allFilesFilterLabel + " (*.*)\0*.*\0");

        Memory file = new Memory(MAX_FILE_LENGTH * 2L);
        file.clear();

        Memory titleMemory = new Memory(MAX_TITLE_LENGTH);
        titleMemory.setWideString(0, title);

        String startDirectory = initialDirectory != null && !initialDirectory.isEmpty()
                ? initialDirectory
                : System.getProperty("user.home");
        Memory directoryMemory = new Memory(MAX_DIRECTORY_LENGTH);
        directoryMemory.setWideString(0, startDirectory);

        // The Pointer fields keep the Memory buffers reachable for the whole
        // native call; a collected buffer would leave GetOpenFileNameW with a
        // dangling pointer.
        ofn.hwndOwner = ownerWindow();
        ofn.hInstance = null;
        ofn.lpstrFilter = filter;
        ofn.lpstrCustomFilter = null;
        ofn.nMaxCustFilter = 0;
        ofn.nFilterIndex = 1;
        ofn.lpstrFile = file;
        ofn.nMaxFile = MAX_FILE_LENGTH;
        ofn.lpstrFileTitle = null;
        ofn.nMaxFileTitle = 0;
        ofn.lpstrInitialDir = directoryMemory;
        ofn.lpstrTitle = titleMemory;
        ofn.Flags = OFN_EXPLORER | OFN_FILEMUSTEXIST | OFN_PATHMUSTEXIST
                | OFN_NOCHANGEDIR | OFN_HIDEREADONLY;
        ofn.lpstrDefExt = null;
        ofn.lCustData = null;
        ofn.lpfnHook = null;
        ofn.lpTemplateName = null;
        ofn.pvReserved = null;
        ofn.dwReserved = 0;
        ofn.FlagsEx = 0;
        ofn.write();

        boolean accepted = Comdlg32.INSTANCE.GetOpenFileNameW(ofn);
        ofn.read();
        if (!accepted) {
            return null;
        }
        String selected = file.getWideString(0);
        return selected == null || selected.isEmpty() ? null : selected;
    }

    /** The GLFW window handle, so the dialog is owned by the game window. */
    private static Pointer ownerWindow() {
        try {
            long window = Minecraft.getInstance().getMainWindow().getHandle();
            long handle = GLFWNativeWin32.glfwGetWin32Window(window);
            return handle == 0L ? null : Pointer.createConstant(handle);
        } catch (Throwable ignored) {
            // A dialog without an owner still works, it is just not modal to
            // the game window.
            return null;
        }
    }

    /** {@code OPENFILENAMEW} from commdlg.h (64-bit layout, size 152). */
    public static class OPENFILENAME extends Structure {
        public int lStructSize;
        public Pointer hwndOwner;
        public Pointer hInstance;
        public Pointer lpstrFilter;
        public Pointer lpstrCustomFilter;
        public int nMaxCustFilter;
        public int nFilterIndex;
        public Pointer lpstrFile;
        public int nMaxFile;
        public Pointer lpstrFileTitle;
        public int nMaxFileTitle;
        public Pointer lpstrInitialDir;
        public Pointer lpstrTitle;
        public int Flags;
        public short nFileOffset;
        public short nFileExtension;
        public Pointer lpstrDefExt;
        public Pointer lCustData;
        public Pointer lpfnHook;
        public Pointer lpTemplateName;
        public Pointer pvReserved;
        public int dwReserved;
        public int FlagsEx;

        @Override
        protected List<String> getFieldOrder() {
            return Arrays.asList(
                    "lStructSize", "hwndOwner", "hInstance", "lpstrFilter",
                    "lpstrCustomFilter", "nMaxCustFilter", "nFilterIndex", "lpstrFile",
                    "nMaxFile", "lpstrFileTitle", "nMaxFileTitle", "lpstrInitialDir",
                    "lpstrTitle", "Flags", "nFileOffset", "nFileExtension",
                    "lpstrDefExt", "lCustData", "lpfnHook", "lpTemplateName",
                    "pvReserved", "dwReserved", "FlagsEx");
        }
    }

    /** Only {@code GetOpenFileNameW} is needed from comdlg32.dll. */
    public interface Comdlg32 extends StdCallLibrary {
        Comdlg32 INSTANCE = Native.loadLibrary("comdlg32", Comdlg32.class);

        boolean GetOpenFileNameW(OPENFILENAME ofn);
    }
}
