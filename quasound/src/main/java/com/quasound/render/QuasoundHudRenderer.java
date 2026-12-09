package com.quasound.render;

import com.quasound.audio.BuiltInMusicPlayer;
import com.quasound.companion.MollyCompanionController;
import com.quasound.config.ConfigManager;
import com.quasound.config.ModConfig;
import com.quasound.lyrics.LyricLine;
import com.quasound.lyrics.LyricsEngine;
import com.quasound.state.HudElementId;
import com.quasound.state.HudPlacement;
import com.quasound.state.ModState;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

public class QuasoundHudRenderer {
    private static final DateTimeFormatter CLOCK_FMT = DateTimeFormatter.ofPattern("HH:mm");

    private final ConfigManager configManager;
    private final ModState state;
    private final LyricsEngine lyricsEngine;
    private final BuiltInMusicPlayer musicPlayer;
    private final MollyCompanionController mollyController;

    public QuasoundHudRenderer(
        ConfigManager configManager,
        ModState state,
        LyricsEngine lyricsEngine,
        BuiltInMusicPlayer musicPlayer,
        MollyCompanionController mollyController
    ) {
        this.configManager = configManager;
        this.state = state;
        this.lyricsEngine = lyricsEngine;
        this.musicPlayer = musicPlayer;
        this.mollyController = mollyController;
    }

    public void render(GuiGraphics g) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.options.hideGui) return;

        ModConfig cfg = configManager.get();
        Font font = mc.font;
        int screenW = mc.getWindow().getGuiScaledWidth();
        int screenH = mc.getWindow().getGuiScaledHeight();

        if (cfg.topBarEnabled && isVisible(cfg, HudElementId.TOP_BAR)) {
            renderTopBar(g, font, cfg, screenW, screenH);
        }
        if (isVisible(cfg, HudElementId.MUSIC_PLAYER)) {
            renderMusicPlayerCard(g, font, cfg, screenW, screenH);
        }
        if (cfg.lyricsEnabled && isVisible(cfg, HudElementId.LYRICS_OVERLAY)) {
            renderLyricsOverlay(g, font, cfg, screenW, screenH);
        }
        if (isVisible(cfg, HudElementId.TIKTOK_CHAT)) {
            renderTikTokChat(g, font, cfg, screenW, screenH);
        }
        if (isVisible(cfg, HudElementId.TIKTOK_GIFT)) {
            renderTikTokGift(g, font, cfg, screenW, screenH);
        }
        if (isVisible(cfg, HudElementId.TIKTOK_TOP_TAP)) {
            renderTikTokTopTap(g, font, cfg, screenW, screenH);
        }
        if (isVisible(cfg, HudElementId.TASKS_HUD)) {
            renderTasksHud(g, font, cfg, screenW, screenH);
        }
        if (isVisible(cfg, HudElementId.CUSTOM_SLIDE_HUD)) {
            renderCustomSlideHud(g, font, cfg, screenW, screenH);
        }
    }

    private boolean isVisible(ModConfig cfg, HudElementId id) {
        HudPlacement p = cfg.placements.get(id);
        return p != null && (p.visible || state.layoutEditMode);
    }

    private String formatText(String raw, ModConfig cfg) {
        if (raw == null) return "";
        return cfg.allCaps ? raw.toUpperCase() : raw;
    }

    private void renderTopBar(GuiGraphics g, Font font, ModConfig cfg, int screenW, int screenH) {
        HudPlacement p = cfg.placements.get(HudElementId.TOP_BAR);
        int w = (cfg.topBarShape == ModConfig.TopBarShape.NOTCH) ? 260 : 240;
        int h = (cfg.topBarMode == ModConfig.TopBarMode.KARAOKE) ? 34 : 24;
        int x = (int) (p.xRatio * screenW) - (w / 2);
        int y = (int) (p.yRatio * screenH);
        x = Math.max(4, Math.min(screenW - w - 4, x));

        LiquidGlassRenderer.drawGlassPanel(g, x, y, w, h, cfg, state.selectedHudElement == HudElementId.TOP_BAR && state.layoutEditMode);

        String titleLine = formatText(state.playback.title + " - " + state.playback.artist, cfg);
        if (cfg.mollyEnabled && (cfg.topBarMode != ModConfig.TopBarMode.KARAOKE || cfg.mollyShowInKaraoke)) {
            titleLine = mollyController.getCompanionBadgeText() + " " + titleLine;
        }
        g.drawString(font, titleLine, x + 8, y + 6, 0xFF000000 | cfg.textColorHex, cfg.textShadow);

        if (cfg.topBarMode == ModConfig.TopBarMode.KARAOKE) {
            LyricLine line = lyricsEngine.getCurrentLine();
            String sub = (line != null) ? line.text() : (cfg.showMusicNoteWhenNoLyrics ? "♪ Instrumental ♪" : "");
            g.drawString(font, formatText(sub, cfg), x + 8, y + 19, 0xFF000000 | cfg.glowColor2Hex, cfg.textShadow);
        } else if (cfg.showRealClock) {
            String clock = LocalTime.now().format(CLOCK_FMT);
            g.drawString(font, clock, x + w - font.width(clock) - 8, y + 6, 0xFFCBD5E1, cfg.textShadow);
        }
    }

    private void renderMusicPlayerCard(GuiGraphics g, Font font, ModConfig cfg, int screenW, int screenH) {
        HudPlacement p = cfg.placements.get(HudElementId.MUSIC_PLAYER);
        int w = 175;
        int h = 68;
        int x = (int) (p.xRatio * screenW);
        int y = (int) (p.yRatio * screenH);

        LiquidGlassRenderer.drawGlassPanel(g, x, y, w, h, cfg, state.selectedHudElement == HudElementId.MUSIC_PLAYER && state.layoutEditMode);
        g.drawString(font, formatText(state.playback.title, cfg), x + 8, y + 7, 0xFF000000 | cfg.textColorHex, cfg.textShadow);
        g.drawString(font, formatText(state.playback.artist + " [" + state.playback.sourceName + "]", cfg), x + 8, y + 19, 0xFF94A3B8, cfg.textShadow);

        int barX = x + 8;
        int barY = y + 32;
        int barW = w - 16;
        float progress = state.playback.durationMs > 0
            ? Math.min(1f, (float) state.playback.positionMs / (float) state.playback.durationMs)
            : 0f;
        g.fill(barX, barY, barX + barW, barY + 3, 0x55FFFFFF);
        g.fill(barX, barY, barX + (int) (barW * progress), barY + 3, 0xFF000000 | cfg.glowColor1Hex);

        String upNext = state.playback.upNextQueue.isEmpty() ? "Up next: -" : "Up next: " + state.playback.upNextQueue.get(0);
        g.drawString(font, upNext, x + 8, y + 42, 0xFFCBD5E1, cfg.textShadow);
        g.drawString(font, state.playback.playing ? "[Playing]" : "[Paused]", x + 8, y + 54, 0xFF000000 | cfg.glowColor2Hex, cfg.textShadow);
    }

    private void renderLyricsOverlay(GuiGraphics g, Font font, ModConfig cfg, int screenW, int screenH) {
        HudPlacement p = cfg.placements.get(HudElementId.LYRICS_OVERLAY);
        int centerX = (int) (p.xRatio * screenW);
        int y = (int) (p.yRatio * screenH);

        List<LyricLine> visible = lyricsEngine.getVisibleWindow();
        if (visible.isEmpty()) {
            if (cfg.showMusicNoteWhenNoLyrics) {
                String note = "♪";
                g.drawString(font, note, centerX - font.width(note) / 2, y, 0xFF000000 | cfg.textColorHex, cfg.textShadow);
            }
            return;
        }

        int lineIdx = 0;
        for (LyricLine line : visible) {
            String text = formatText(line.text(), cfg);
            int color = (lineIdx == 0) ? (0xFF000000 | cfg.textColorHex) : 0xAA94A3B8;
            g.drawString(font, text, centerX - font.width(text) / 2, y + (lineIdx * 14), color, cfg.textShadow);
            if (cfg.romanizeJpnKorRusEll && line.romanizedText() != null && !line.romanizedText().isEmpty()) {
                String rom = line.romanizedText();
                g.drawString(font, rom, centerX - font.width(rom) / 2, y + (lineIdx * 14) + 10, 0xFF000000 | cfg.glowColor2Hex, cfg.textShadow);
            }
            lineIdx++;
        }
    }

    private void renderTikTokChat(GuiGraphics g, Font font, ModConfig cfg, int screenW, int screenH) {
        HudPlacement p = cfg.placements.get(HudElementId.TIKTOK_CHAT);
        int x = (int) (p.xRatio * screenW);
        int y = (int) (p.yRatio * screenH);
        int w = 175;
        int h = 68;
        LiquidGlassRenderer.drawGlassPanel(g, x, y, w, h, cfg, state.selectedHudElement == HudElementId.TIKTOK_CHAT && state.layoutEditMode);
        g.drawString(font, "TikTok Live (" + state.viewerCount + " views)", x + 6, y + 5, 0xFF000000 | cfg.glowColor1Hex, cfg.textShadow);

        int row = 0;
        for (ModState.ChatBubble bubble : state.chatQueue) {
            if (row >= Math.min(4, cfg.maxChatBubbles)) break;
            String msg = bubble.sender() + ": " + bubble.message();
            g.drawString(font, msg, x + 6, y + 18 + (row * 11), 0xFFF8FAFC, cfg.textShadow);
            row++;
        }
    }

    private void renderTikTokGift(GuiGraphics g, Font font, ModConfig cfg, int screenW, int screenH) {
        ModState.GiftEvent latest = state.giftQueue.peekLast();
        if (latest == null && !state.layoutEditMode) return;
        HudPlacement p = cfg.placements.get(HudElementId.TIKTOK_GIFT);
        int x = (int) (p.xRatio * screenW);
        int y = (int) (p.yRatio * screenH);
        int w = 155;
        int h = 24;
        LiquidGlassRenderer.drawGlassPanel(g, x, y, w, h, cfg, state.selectedHudElement == HudElementId.TIKTOK_GIFT && state.layoutEditMode);
        String text = (latest != null)
            ? latest.sender() + " sent " + latest.giftName() + " x" + latest.count()
            : "Gift Notif Preview";
        g.drawString(font, text, x + 6, y + 8, 0xFFF472B6, cfg.textShadow);
    }

    private void renderTikTokTopTap(GuiGraphics g, Font font, ModConfig cfg, int screenW, int screenH) {
        HudPlacement p = cfg.placements.get(HudElementId.TIKTOK_TOP_TAP);
        int x = (int) (p.xRatio * screenW);
        int y = (int) (p.yRatio * screenH);
        int w = 155;
        int h = 22;
        LiquidGlassRenderer.drawGlassPanel(g, x, y, w, h, cfg, state.selectedHudElement == HudElementId.TIKTOK_TOP_TAP && state.layoutEditMode);
        g.drawString(font, "Top Tap: " + state.topTapUser + " (" + state.likeCount + ")", x + 6, y + 7, 0xFF38BDF8, cfg.textShadow);
    }

    private void renderTasksHud(GuiGraphics g, Font font, ModConfig cfg, int screenW, int screenH) {
        HudPlacement p = cfg.placements.get(HudElementId.TASKS_HUD);
        int x = (int) (p.xRatio * screenW);
        int y = (int) (p.yRatio * screenH);
        int w = 155;
        int h = 52;
        LiquidGlassRenderer.drawGlassPanel(g, x, y, w, h, cfg, state.selectedHudElement == HudElementId.TASKS_HUD && state.layoutEditMode);
        g.drawString(font, "Tasks", x + 6, y + 5, 0xFF000000 | cfg.glowColor2Hex, cfg.textShadow);
        for (int i = 0; i < Math.min(3, state.taskItems.size()); i++) {
            g.drawString(font, "- " + state.taskItems.get(i), x + 6, y + 17 + (i * 11), 0xFFE2E8F0, cfg.textShadow);
        }
    }

    private void renderCustomSlideHud(GuiGraphics g, Font font, ModConfig cfg, int screenW, int screenH) {
        HudPlacement p = cfg.placements.get(HudElementId.CUSTOM_SLIDE_HUD);
        int x = (int) (p.xRatio * screenW);
        int y = (int) (p.yRatio * screenH);
        int w = 155;
        int h = 22;
        LiquidGlassRenderer.drawGlassPanel(g, x, y, w, h, cfg, state.selectedHudElement == HudElementId.CUSTOM_SLIDE_HUD && state.layoutEditMode);
        g.drawString(font, cfg.customSlideText, x + 6, y + 7, 0xFFF8FAFC, cfg.textShadow);
    }
}
