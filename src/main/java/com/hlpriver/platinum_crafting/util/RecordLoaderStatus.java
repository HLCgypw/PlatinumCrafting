package com.hlpriver.platinum_crafting.util;

import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TranslationTextComponent;

/**
 * Every state the record loader GUI can display in the black status bar.
 *
 * <p>The ordinal is used on the wire (see {@code RecordLoaderSyncMessage}), so
 * new constants must be appended at the end; {@link #byId(int)} is defensive
 * against a client running an older build of the mod.</p>
 */
public enum RecordLoaderStatus {
    /** Nothing selected yet, machine idle. */
    IDLE("idle"),
    /** A file was picked but nothing has been verified yet. */
    FILE_SELECTED("file_selected"),
    /** Everything checks out and recording may start. */
    READY("ready"),
    NO_FILE("no_file"),
    NO_DISC("no_disc"),
    ALREADY_RECORDED("already_recorded"),
    INVALID_FILE("invalid_file"),
    OUTPUT_OCCUPIED("output_occupied"),
    RECORDING("recording"),
    SUCCESS("success"),
    COPY_FAILED("copy_failed"),
    PLAY_FAILED("play_failed"),
    NOT_PLAYABLE("not_playable"),
    TOO_FAR("too_far"),
    INVALID_ACTION("invalid_action");

    private static final RecordLoaderStatus[] VALUES = values();
    private final String key;

    RecordLoaderStatus(String id) {
        this.key = "gui.platinum_crafting.record_loader.status." + id;
    }

    public String getTranslationKey() {
        return this.key;
    }

    /**
     * Builds the translated status line. {@code args} are substituted into the
     * language entry (for example the offending file name).
     */
    public ITextComponent getText(Object... args) {
        return new TranslationTextComponent(this.key, args);
    }

    /** Whether this status is an error that should be drawn in red. */
    public boolean isError() {
        switch (this) {
            case NO_FILE:
            case NO_DISC:
            case ALREADY_RECORDED:
            case INVALID_FILE:
            case OUTPUT_OCCUPIED:
            case COPY_FAILED:
            case PLAY_FAILED:
            case NOT_PLAYABLE:
            case TOO_FAR:
            case INVALID_ACTION:
                return true;
            default:
                return false;
        }
    }

    public static RecordLoaderStatus byId(int id) {
        if (id < 0 || id >= VALUES.length) {
            return IDLE;
        }
        return VALUES[id];
    }
}
