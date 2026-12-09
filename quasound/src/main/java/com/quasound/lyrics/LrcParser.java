package com.quasound.lyrics;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class LrcParser {
    private static final Pattern LINE_PATTERN = Pattern.compile("^\\[(\\d{1,2}):(\\d{2})(?:\\.(\\d{1,3}))?\\](.*)$");

    private LrcParser() {}

    public static List<LyricLine> parse(String rawLrc) {
        List<LyricLine> result = new ArrayList<>();
        if (rawLrc == null || rawLrc.isBlank()) {
            return result;
        }
        for (String rawLine : rawLrc.split("\\R")) {
            Matcher matcher = LINE_PATTERN.matcher(rawLine.trim());
            if (!matcher.matches()) continue;
            long min = Long.parseLong(matcher.group(1));
            long sec = Long.parseLong(matcher.group(2));
            String msPart = matcher.group(3);
            long ms = 0L;
            if (msPart != null) {
                if (msPart.length() == 1) ms = Long.parseLong(msPart) * 100L;
                else if (msPart.length() == 2) ms = Long.parseLong(msPart) * 10L;
                else ms = Long.parseLong(msPart.substring(0, 3));
            }
            String text = matcher.group(4).trim();
            String romanized = Romanizer.romanizeIfNeeded(text);
            result.add(new LyricLine(min * 60_000L + sec * 1_000L + ms, text, romanized));
        }
        result.sort(Comparator.comparingLong(LyricLine::timeMs));
        return result;
    }
}
