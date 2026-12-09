package com.quasound.ui;

import com.mojang.blaze3d.platform.InputConstants;
import com.quasound.audio.BuiltInMusicPlayer;
import com.quasound.config.ConfigManager;
import com.quasound.state.ModState;
import com.quasound.tiktok.TikTokLiveController;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;

public final class QuasoundKeybinds {
    private QuasoundKeybinds() {}

    public static void register(
        ConfigManager configManager,
        ModState state,
        BuiltInMusicPlayer player,
        TikTokLiveController tiktok
    ) {
        KeyMapping openMenu = KeyBindingHelper.registerKeyBinding(new KeyMapping(
            "key.quasound.open_settings", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, "category.quasound"
        ));
        KeyMapping openLayout = KeyBindingHelper.registerKeyBinding(new KeyMapping(
            "key.quasound.open_layout", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_K, "category.quasound"
        ));
        KeyMapping playPause = KeyBindingHelper.registerKeyBinding(new KeyMapping(
            "key.quasound.play_pause", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_P, "category.quasound"
        ));
        KeyMapping nextTrack = KeyBindingHelper.registerKeyBinding(new KeyMapping(
            "key.quasound.next_track", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_BRACKET, "category.quasound"
        ));
        KeyMapping prevTrack = KeyBindingHelper.registerKeyBinding(new KeyMapping(
            "key.quasound.prev_track", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_LEFT_BRACKET, "category.quasound"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenu.consumeClick()) {
                client.setScreen(new QuasoundSettingsScreen(configManager, state, player, tiktok));
            }
            while (openLayout.consumeClick()) {
                client.setScreen(new LookAndPlaceScreen(configManager, state));
            }
            while (playPause.consumeClick()) {
                player.togglePlayPause();
            }
            while (nextTrack.consumeClick()) {
                player.nextTrack();
            }
            while (prevTrack.consumeClick()) {
                player.prevTrack();
            }
        });
    }
}
