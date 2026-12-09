package com.quasound.render;

import com.quasound.config.ConfigManager;
import com.quasound.config.ModConfig;
import com.quasound.state.ModState;

public class SkyEffectRenderer {
    private final ConfigManager configManager;
    private final ModState state;
    private float phase = 0f;

    public SkyEffectRenderer(ConfigManager configManager, ModState state) {
        this.configManager = configManager;
        this.state = state;
    }

    public void tick(long nowMs) {
        ModConfig cfg = configManager.get();
        float speed = cfg.skyReactiveToMusic ? (0.02f + state.playback.audioLevel * 0.05f) : 0.01f;
        phase = (phase + speed) % 360f;
    }

    public float getPhase() {
        return phase;
    }
}
