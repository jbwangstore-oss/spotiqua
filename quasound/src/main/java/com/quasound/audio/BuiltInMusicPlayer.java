package com.quasound.audio;

import com.quasound.config.ConfigManager;
import com.quasound.lyrics.LyricsEngine;
import com.quasound.state.ModState;
import java.util.List;

public class BuiltInMusicPlayer {
    public record DemoTrack(String title, String artist, long durationMs, String lrc) {}

    private final ConfigManager configManager;
    private final ModState state;
    private final LyricsEngine lyricsEngine;
    private final List<DemoTrack> playlist;
    private int trackIndex = 0;
    private long lastTickMs = 0L;

    public BuiltInMusicPlayer(ConfigManager configManager, ModState state, LyricsEngine lyricsEngine) {
        this.configManager = configManager;
        this.state = state;
        this.lyricsEngine = lyricsEngine;
        this.playlist = List.of(
            new DemoTrack(
                "Liquid Glass Dreams",
                "Quasound",
                65_000L,
                "[00:00.00] Floating above the pixel sky\n" +
                "[00:05.00] Liquid glass glowing in the night\n" +
                "[00:11.00] Molly dancing on the top bar beat\n" +
                "[00:18.00] Stars align to the rhythm we keep\n" +
                "[00:26.00] Every lyric synced in real time\n" +
                "[00:34.00] Across the aurora horizon line"
            ),
            new DemoTrack(
                "Neon Aurora",
                "Sir Quasont",
                55_000L,
                "[00:00.00] Aurora waves across the world\n" +
                "[00:06.00] Neon lights and melodies unfurl\n" +
                "[00:13.00] Karaoke mode in dynamic island\n" +
                "[00:20.00] Music flowing through the highland"
            )
        );
    }

    public void loadDemoTrack() {
        applyTrack(playlist.get(trackIndex), System.currentTimeMillis());
    }

    private void applyTrack(DemoTrack track, long nowMs) {
        state.playback.title = track.title();
        state.playback.artist = track.artist();
        state.playback.durationMs = track.durationMs();
        state.playback.positionMs = 0L;
        state.playback.playing = true;
        state.trackChangedAtMs = nowMs;
        state.playback.upNextQueue.clear();
        for (int i = 1; i < playlist.size(); i++) {
            DemoTrack next = playlist.get((trackIndex + i) % playlist.size());
            state.playback.upNextQueue.add(next.title() + " - " + next.artist());
        }
        lyricsEngine.loadLrc(track.lrc());
    }

    public void togglePlayPause() {
        state.playback.playing = !state.playback.playing;
        lastTickMs = System.currentTimeMillis();
    }

    public void nextTrack() {
        trackIndex = (trackIndex + 1) % playlist.size();
        applyTrack(playlist.get(trackIndex), System.currentTimeMillis());
    }

    public void prevTrack() {
        trackIndex = (trackIndex - 1 + playlist.size()) % playlist.size();
        applyTrack(playlist.get(trackIndex), System.currentTimeMillis());
    }

    public void queueSongRequest(String requester, String query) {
        state.playback.upNextQueue.add(query + " (req: " + requester + ")");
    }

    public void tick(long nowMs) {
        if (lastTickMs == 0L) {
            lastTickMs = nowMs;
            return;
        }
        long delta = Math.max(0L, nowMs - lastTickMs);
        lastTickMs = nowMs;

        state.playback.sourceName = switch (configManager.get().musicSource) {
            case AUTO -> "Auto (ZMusic)";
            case SPOTIFY -> "Spotify";
            case YT_MUSIC -> "YT Music";
            case SOUNDCLOUD -> "SoundCloud";
            case BUILTIN_ZMUSIC -> "ZMusic Mode";
        };

        if (!state.playback.playing) {
            state.playback.audioLevel *= 0.85f;
            return;
        }

        state.playback.positionMs += delta;
        state.playback.audioLevel = 0.5f + 0.5f * (float) Math.sin(nowMs / 180.0);
        if (state.playback.positionMs >= state.playback.durationMs) {
            nextTrack();
        }
    }
}
