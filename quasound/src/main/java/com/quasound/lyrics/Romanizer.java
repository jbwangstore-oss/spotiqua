package com.quasound.lyrics;

public final class Romanizer {
    private Romanizer() {}

    public static boolean containsNonLatinScript(String text) {
        if (text == null || text.isEmpty()) return false;
        for (int i = 0; i < text.length(); i++) {
            Character.UnicodeScript script = Character.UnicodeScript.of(text.codePointAt(i));
            if (script == Character.UnicodeScript.HIRAGANA
                || script == Character.UnicodeScript.KATAKANA
                || script == Character.UnicodeScript.HAN
                || script == Character.UnicodeScript.HANGUL
                || script == Character.UnicodeScript.CYRILLIC
                || script == Character.UnicodeScript.GREEK) {
                return true;
            }
        }
        return false;
    }

    public static String romanizeIfNeeded(String text) {
        if (!containsNonLatinScript(text)) return "";
        return "[Romanized] " + text;
    }
}
