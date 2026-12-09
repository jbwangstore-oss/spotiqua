package com.quasound.tiktok;

import com.quasound.audio.BuiltInMusicPlayer;
import com.quasound.config.ConfigManager;
import com.quasound.config.ModConfig;
import com.quasound.state.ModState;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.minecraft.client.Minecraft;

public class TikTokLiveController {
    private final ConfigManager configManager;
    private final ModState state;
    private final BuiltInMusicPlayer musicPlayer;
    private final Random random = new Random();
    private final Map<String, Long> requesterCooldowns = new HashMap<>();
    private long nextSimEventMs = 0L;

    private static final List<String> SAMPLE_USERS = List.of("luna_mc", "kael.gg", "sora_live", "mira_chan", "ryu_craft");
    private static final List<String> SAMPLE_CHATS = List.of(
        "Lagu nya enak banget!",
        "Liquid glass HUD nya clean!",
        "!sr Starlight Melody",
        "Halo Molly!",
        "Semangat live nya!"
    );

    public TikTokLiveController(ConfigManager configManager, ModState state, BuiltInMusicPlayer musicPlayer) {
        this.configManager = configManager;
        this.state = state;
        this.musicPlayer = musicPlayer;
    }

    public void tick(Minecraft client, long nowMs) {
        ModConfig cfg = configManager.get();
        if (cfg.tiktokAutoConnectInWorld && client.level != null && !state.tiktokConnected) {
            state.tiktokConnected = true;
        }

        if (cfg.tiktokTestLiveMode && state.tiktokConnected && nowMs >= nextSimEventMs) {
            nextSimEventMs = nowMs + 3200L;
            String user = SAMPLE_USERS.get(random.nextInt(SAMPLE_USERS.size()));
            String chat = SAMPLE_CHATS.get(random.nextInt(SAMPLE_CHATS.size()));
            String gift = (random.nextInt(4) == 0) ? "Rose" : null;
            handleIncomingEvent(user, chat, gift, 1, nowMs);
        }

        long maxAgeMs = (long) (cfg.chatBubbleDurationSec * 1000f);
        if (!cfg.chatBubbleStay) {
            while (!state.chatQueue.isEmpty() && (nowMs - state.chatQueue.peekFirst().createdAtMs()) > maxAgeMs) {
                state.chatQueue.pollFirst();
            }
        }
        while (!state.giftQueue.isEmpty() && (nowMs - state.giftQueue.peekFirst().createdAtMs()) > 4500L) {
            state.giftQueue.pollFirst();
        }
    }

    public void handleIncomingEvent(String sender, String chat, String gift, int giftCount, long nowMs) {
        ModConfig cfg = configManager.get();
        state.pushSimulatedLiveEvent(sender, chat, gift, giftCount, nowMs);

        if (cfg.songRequestEnabled && chat != null && chat.startsWith(cfg.songRequestPrefix)) {
            String query = chat.substring(cfg.songRequestPrefix.length()).trim();
            if (!query.isEmpty()) {
                long lastReq = requesterCooldowns.getOrDefault(sender, 0L);
                if (nowMs - lastReq >= cfg.songRequestCooldownSec * 1000L) {
                    requesterCooldowns.put(sender, nowMs);
                    musicPlayer.queueSongRequest(sender, query);
                }
            }
        }
    }

    public void triggerTestBurst() {
        long now = System.currentTimeMillis();
        state.tiktokConnected = true;
        handleIncomingEvent("quasont_fan", "Test Live Gift & Chat!", "Galaxy", 1, now);
    }
}
