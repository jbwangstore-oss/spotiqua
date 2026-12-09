package com.quasound.state;

public enum HudElementId {
    TOP_BAR("Top Bar"),
    MUSIC_PLAYER("Music Player"),
    LYRICS_OVERLAY("Lyrics Overlay"),
    KEYSTROKES("Keystrokes"),
    CPS("CPS Counter"),
    KEYS("Keys HUD"),
    TASKS_HUD("Tasks HUD"),
    CUSTOM_SLIDE_HUD("Custom Slide HUD"),
    RPG_HUD("RPG HUD"),
    TIKTOK_CHAT("TikTok Live Chat"),
    TIKTOK_GIFT("TikTok Gift Notif"),
    TIKTOK_TOP_TAP("TikTok Top Tap");

    private final String displayName;

    HudElementId(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
