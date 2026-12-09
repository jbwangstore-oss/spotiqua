package com.quasound;

import com.quasound.audio.BuiltInMusicPlayer;
import com.quasound.companion.MollyCompanionController;
import com.quasound.config.ConfigManager;
import com.quasound.lyrics.LyricsEngine;
import com.quasound.render.QuasoundHudRenderer;
import com.quasound.render.SkyEffectRenderer;
import com.quasound.state.ModState;
import com.quasound.tiktok.TikTokLiveController;
import com.quasound.ui.QuasoundKeybinds;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.loader.api.FabricLoader;

public class QuasoundClient implements ClientModInitializer {
    public static final String MOD_ID = "quasound";

    private static ConfigManager configManager;
    private static ModState modState;
    private static BuiltInMusicPlayer musicPlayer;
    private static LyricsEngine lyricsEngine;
    private static MollyCompanionController mollyController;
    private static TikTokLiveController tikTokController;
    private static QuasoundHudRenderer hudRenderer;
    private static SkyEffectRenderer skyRenderer;

    @Override
    public void onInitializeClient() {
        modState = new ModState();
        configManager = new ConfigManager(FabricLoader.getInstance().getConfigDir());
        configManager.load();

        lyricsEngine = new LyricsEngine(configManager, modState);
        musicPlayer = new BuiltInMusicPlayer(configManager, modState, lyricsEngine);
        mollyController = new MollyCompanionController(configManager, modState);
        tikTokController = new TikTokLiveController(configManager, modState, musicPlayer);
        hudRenderer = new QuasoundHudRenderer(configManager, modState, lyricsEngine, musicPlayer, mollyController);
        skyRenderer = new SkyEffectRenderer(configManager, modState);

        musicPlayer.loadDemoTrack();
        QuasoundKeybinds.register(configManager, modState, musicPlayer, tikTokController);

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            long nowMs = System.currentTimeMillis();
            musicPlayer.tick(nowMs);
            lyricsEngine.tick(nowMs);
            mollyController.tick(client, nowMs);
            tikTokController.tick(client, nowMs);
            skyRenderer.tick(nowMs);
        });

        HudRenderCallback.EVENT.register((guiGraphics, tickCounter) -> {
            hudRenderer.render(guiGraphics);
        });
    }

    public static ConfigManager config() {
        return configManager;
    }

    public static ModState state() {
        return modState;
    }

    public static BuiltInMusicPlayer player() {
        return musicPlayer;
    }

    public static LyricsEngine lyrics() {
        return lyricsEngine;
    }

    public static TikTokLiveController tiktok() {
        return tikTokController;
    }
}
