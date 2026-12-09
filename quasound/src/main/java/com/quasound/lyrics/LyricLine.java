package com.quasound.lyrics;

public record LyricLine(long timeMs, String text, String romanizedText) {
    public LyricLine(long timeMs, String text) {
        this(timeMs, text, "");
    }
}
