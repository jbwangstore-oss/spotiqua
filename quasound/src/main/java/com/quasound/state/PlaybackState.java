package com.quasound.state;

import java.util.ArrayList;
import java.util.List;

public class PlaybackState {
    public boolean playing = false;
    public String title = "Midnight Aurora";
    public String artist = "Quasound Studio";
    public String sourceName = "Built-in (ZMusic)";
    public long positionMs = 0L;
    public long durationMs = 180_000L;
    public float audioLevel = 0.0f;
    public final List<String> upNextQueue = new ArrayList<>();
}
