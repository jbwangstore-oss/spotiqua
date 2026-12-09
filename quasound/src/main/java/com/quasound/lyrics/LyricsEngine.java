package com.quasound.lyrics;

import com.quasound.config.ConfigManager;
import com.quasound.config.ModConfig;
import com.quasound.state.ModState;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class LyricsEngine {
    private final ConfigManager configManager;
    private final ModState state;
    private List<LyricLine> lines = new ArrayList<>();
    private int currentIndex = -1;

    public LyricsEngine(ConfigManager configManager, ModState state) {
        this.configManager = configManager;
        this.state = state;
    }

    public void loadLrc(String rawLrc) {
        this.lines = LrcParser.parse(rawLrc);
        this.currentIndex = -1;
    }

    public void tick(long nowMs) {
        if (lines.isEmpty()) {
            currentIndex = -1;
            return;
        }
        ModConfig cfg = configManager.get();
        long effectivePos = state.playback.positionMs + cfg.timingOffsetMs;
        int found = -1;
        for (int i = 0; i < lines.size(); i++) {
            if (lines.get(i).timeMs() <= effectivePos) {
                found = i;
            } else {
                break;
            }
        }
        currentIndex = found;
    }

    public LyricLine getCurrentLine() {
        if (currentIndex < 0 || currentIndex >= lines.size()) return null;
        return lines.get(currentIndex);
    }

    public List<LyricLine> getVisibleWindow() {
        ModConfig cfg = configManager.get();
        if (!cfg.lyricsEnabled || lines.isEmpty() || currentIndex < 0) {
            return Collections.emptyList();
        }
        int max = Math.max(1, cfg.maxLyricLines);
        int end = Math.min(lines.size(), currentIndex + max);
        return lines.subList(currentIndex, end);
    }

    public float getCurrentLineProgress() {
        if (currentIndex < 0 || currentIndex >= lines.size()) return 0f;
        ModConfig cfg = configManager.get();
        long effectivePos = state.playback.positionMs + cfg.timingOffsetMs;
        long start = lines.get(currentIndex).timeMs();
        long end = (currentIndex + 1 < lines.size())
            ? lines.get(currentIndex + 1).timeMs()
            : Math.max(start + 2500L, state.playback.durationMs);
        if (end <= start) return 1f;
        return Math.max(0f, Math.min(1f, (float) (effectivePos - start) / (float) (end - start)));
    }

    public boolean hasLyrics() {
        return !lines.isEmpty();
    }
}
