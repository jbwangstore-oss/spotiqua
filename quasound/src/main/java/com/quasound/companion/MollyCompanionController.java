package com.quasound.companion;

import com.quasound.config.ConfigManager;
import com.quasound.config.ModConfig;
import com.quasound.state.ModState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

public class MollyCompanionController {
    private final ConfigManager configManager;
    private final ModState state;
    private float lastHealth = -1f;

    public MollyCompanionController(ConfigManager configManager, ModState state) {
        this.configManager = configManager;
        this.state = state;
    }

    public void tick(Minecraft client, long nowMs) {
        ModConfig cfg = configManager.get();
        if (!cfg.mollyEnabled) return;

        LocalPlayer player = client.player;
        if (player != null) {
            float hp = player.getHealth();
            if (lastHealth > 0f && hp < lastHealth) {
                state.triggerReaction("HURT!", nowMs, 2000L);
            }
            lastHealth = hp;

            if (nowMs > state.reactionUntilMs) {
                if (player.isOnFire()) {
                    state.lastReaction = "FIRE!";
                } else if (player.isSleeping()) {
                    state.lastReaction = "SLEEPING";
                } else if (player.isUsingItem()) {
                    state.lastReaction = "EATING";
                } else if (client.level != null && client.level.isRaining()) {
                    state.lastReaction = "RAIN";
                } else if (state.playback.playing) {
                    state.lastReaction = cfg.mollyHeadphonesWhenPlaying ? "VIBING [HP]" : "VIBING";
                } else {
                    state.lastReaction = "IDLE";
                }
            }
        }
    }

    public String getCompanionBadgeText() {
        ModConfig cfg = configManager.get();
        String modelTag = switch (cfg.mollyModel) {
            case ORIGINAL -> "Molly";
            case MOCHI_CAT -> "Mochi";
            case ANYA_SPIRIT -> "Anya";
            case DEATHBAT -> "Deathbat";
            case VOID_REAPER -> "Reaper";
            case METAL_SKULL -> "Skull";
        };
        return "[" + modelTag + ": " + state.lastReaction + "]";
    }
}
