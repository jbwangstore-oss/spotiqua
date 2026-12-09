package com.quasound.config;

import com.quasound.state.HudElementId;
import com.quasound.state.HudPlacement;
import java.util.EnumMap;
import java.util.Map;

public class ModConfig {
    public enum LyricsStyleMode { SKY, FLOATING }
    public enum TopBarMode { KARAOKE, SIMPLE }
    public enum TopBarShape { DYNAMIC_ISLAND, NOTCH }
    public enum UiTheme { BLACK_BIRD, LIQUID_GLASS, FROSTED_GLASS }
    public enum GlassStyle { SOFT_AIRY_GLASS, BENTO_STUDIO }
    public enum GraphicsQuality { ULTRA_LOW, LOW, MEDIUM, HIGH }
    public enum MusicSource { AUTO, SPOTIFY, YT_MUSIC, SOUNDCLOUD, BUILTIN_ZMUSIC }
    public enum MollyModel { ORIGINAL, MOCHI_CAT, ANYA_SPIRIT, DEATHBAT, VOID_REAPER, METAL_SKULL }
    public enum MollyAnchor { LEFT, CENTER, RIGHT, CUSTOM }

    // 1. Lyrics
    public boolean lyricsEnabled = true;
    public boolean showLyricsInCaves = true;
    public boolean showMusicNoteWhenNoLyrics = true;
    public boolean disableWorldFloatingLyricsKeepHud = false;
    public boolean romanizeJpnKorRusEll = true;
    public LyricsStyleMode lyricsStyle = LyricsStyleMode.FLOATING;
    public int maxLyricLines = 2;
    public float lyricScale = 1.0f;
    public float lyricRenderDistance = 24.0f;
    public boolean wordByWord = true;
    public float lyricOpacity = 0.95f;
    public String lyricAnimation = "FADE_SLIDE";
    public float lyricAnimationSpeed = 1.0f;
    public int timingOffsetMs = 0;

    // 2. Style
    public String lyricFont = "default";
    public String menuFont = "default";
    public boolean textShadow = true;
    public boolean allCaps = false;
    public String colorPreset = "LAVENDER";
    public int textColorHex = 0xFFFFFF;
    public int glowColor1Hex = 0xA855F7;
    public int glowColor2Hex = 0x38BDF8;

    // 3. Sky
    public boolean snowEffect = false;
    public boolean randomSkyPerSong = false;
    public String customSkyImagePath = "";
    public String skyStyle = "AURORA";
    public boolean skyReactiveToMusic = true;
    public boolean realisticWeather = false;
    public boolean hideClouds = false;
    public boolean daylightSky = false;
    public boolean starConstellations = true;
    public boolean chromaMode = false;
    public int chromaColorHex = 0xEC4899;

    // 4. Display & Liquid Glass
    public boolean topBarEnabled = true;
    public TopBarMode topBarMode = TopBarMode.KARAOKE;
    public TopBarShape topBarShape = TopBarShape.DYNAMIC_ISLAND;
    public UiTheme uiTheme = UiTheme.LIQUID_GLASS;
    public boolean uiBlurEnabled = true;
    public GlassStyle glassStyle = GlassStyle.SOFT_AIRY_GLASS;
    public GraphicsQuality graphicsQuality = GraphicsQuality.MEDIUM;
    public float glassOpacity = 0.55f;
    public float cornerRadius = 10.0f;
    public int glassTintHex = 0x161B2E;
    public boolean showRealClock = true;
    public boolean showMcDay = false;
    public boolean showTikTokStatsWhenIdle = true;
    public boolean showCoords = false;
    public boolean showPing = false;
    public boolean showFps = true;
    public boolean autoHideHud = false;
    public boolean softSoundOnTrackChange = true;

    // 5. Molly
    public boolean mollyEnabled = true;
    public boolean mollyShowInKaraoke = true;
    public boolean mollyHeadphonesWhenPlaying = true;
    public MollyModel mollyModel = MollyModel.ORIGINAL;
    public int mollyBodyTintHex = 0xF472B6;
    public String mollyHead = "default";
    public String mollyFace = "happy";
    public String mollyOutfit = "hoodie";
    public String mollyAura = "sparkle";
    public MollyAnchor mollyIdleAnchor = MollyAnchor.LEFT;
    public MollyAnchor mollyPlayingAnchor = MollyAnchor.LEFT;
    public float mollyCustomX = 0.15f;
    public float mollyCustomY = 0.05f;

    // 6. TikTok
    public String tiktokUsername = "";
    public String tiktokApiEndpoint = "";
    public boolean tiktokAutoConnectInWorld = false;
    public boolean tiktokTestLiveMode = true;
    public int maxChatBubbles = 5;
    public float chatBubbleDurationSec = 6.0f;
    public boolean chatBubbleStay = false;
    public boolean smartReadQueue = true;
    public String chatEnterAnimation = "SLIDE_UP";
    public boolean aquaSfx = true;
    public boolean chatSfx = true;
    public boolean giftSfx = true;
    public String sfxPreset = "SOFT_POP";
    public float sfxPitch = 1.0f;
    public boolean songRequestEnabled = false;
    public String songRequestPrefix = "!sr ";
    public int songRequestCooldownSec = 15;

    // 7. Extra, Music Source, Performance, Controls
    public MusicSource musicSource = MusicSource.AUTO;
    public boolean zmusicStandaloneMode = true;
    public boolean menuSounds = true;
    public String customSlideText = "Quasound Live Overlay";
    public Map<HudElementId, HudPlacement> placements = createDefaultPlacements();

    public static Map<HudElementId, HudPlacement> createDefaultPlacements() {
        Map<HudElementId, HudPlacement> map = new EnumMap<>(HudElementId.class);
        map.put(HudElementId.TOP_BAR, new HudPlacement(0.50f, 0.02f, 1.0f, true));
        map.put(HudElementId.MUSIC_PLAYER, new HudPlacement(0.02f, 0.22f, 1.0f, true));
        map.put(HudElementId.LYRICS_OVERLAY, new HudPlacement(0.50f, 0.78f, 1.0f, true));
        map.put(HudElementId.KEYSTROKES, new HudPlacement(0.02f, 0.65f, 1.0f, false));
        map.put(HudElementId.CPS, new HudPlacement(0.02f, 0.56f, 1.0f, false));
        map.put(HudElementId.KEYS, new HudPlacement(0.02f, 0.60f, 1.0f, false));
        map.put(HudElementId.TASKS_HUD, new HudPlacement(0.76f, 0.22f, 1.0f, false));
        map.put(HudElementId.CUSTOM_SLIDE_HUD, new HudPlacement(0.76f, 0.42f, 1.0f, false));
        map.put(HudElementId.RPG_HUD, new HudPlacement(0.50f, 0.87f, 1.0f, false));
        map.put(HudElementId.TIKTOK_CHAT, new HudPlacement(0.02f, 0.52f, 1.0f, true));
        map.put(HudElementId.TIKTOK_GIFT, new HudPlacement(0.76f, 0.12f, 1.0f, true));
        map.put(HudElementId.TIKTOK_TOP_TAP, new HudPlacement(0.76f, 0.04f, 1.0f, true));
        return map;
    }

    public void applyColorPreset(String preset) {
        this.colorPreset = preset;
        switch (preset) {
            case "NEON_PINK" -> {
                textColorHex = 0xFFF1F2;
                glowColor1Hex = 0xEC4899;
                glowColor2Hex = 0xF43F5E;
            }
            case "MATRIX" -> {
                textColorHex = 0xECFDF5;
                glowColor1Hex = 0x10B981;
                glowColor2Hex = 0x059669;
            }
            case "SAKURA" -> {
                textColorHex = 0xFDF2F8;
                glowColor1Hex = 0xF472B6;
                glowColor2Hex = 0xFBCFE8;
            }
            default -> {
                this.colorPreset = "LAVENDER";
                textColorHex = 0xFFFFFF;
                glowColor1Hex = 0xA855F7;
                glowColor2Hex = 0x38BDF8;
            }
        }
    }

    public void applyAllOffMaxFps() {
        this.uiBlurEnabled = false;
        this.graphicsQuality = GraphicsQuality.ULTRA_LOW;
        this.snowEffect = false;
        this.skyReactiveToMusic = false;
        this.starConstellations = false;
        this.chromaMode = false;
        this.mollyEnabled = false;
        this.chatSfx = false;
        this.giftSfx = false;
        this.aquaSfx = false;
    }

    public void applyEverythingBackOn() {
        this.uiBlurEnabled = true;
        this.graphicsQuality = GraphicsQuality.MEDIUM;
        this.snowEffect = true;
        this.skyReactiveToMusic = true;
        this.starConstellations = true;
        this.mollyEnabled = true;
        this.chatSfx = true;
        this.giftSfx = true;
        this.aquaSfx = true;
    }

    public void ensureNonNullPlacements() {
        Map<HudElementId, HudPlacement> defaults = createDefaultPlacements();
        if (this.placements == null) {
            this.placements = defaults;
            return;
        }
        for (Map.Entry<HudElementId, HudPlacement> entry : defaults.entrySet()) {
            HudPlacement existing = this.placements.get(entry.getKey());
            if (existing == null) {
                this.placements.put(entry.getKey(), entry.getValue().copy());
            } else {
                this.placements.put(entry.getKey(),
                    new HudPlacement(existing.xRatio, existing.yRatio, existing.scale, existing.visible));
            }
        }
    }
}
