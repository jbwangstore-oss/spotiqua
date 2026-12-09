package com.quasound.ui;

import com.quasound.audio.BuiltInMusicPlayer;
import com.quasound.config.ConfigManager;
import com.quasound.config.ModConfig;
import com.quasound.render.LiquidGlassRenderer;
import com.quasound.state.ModState;
import com.quasound.tiktok.TikTokLiveController;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class QuasoundSettingsScreen extends Screen {
    private enum Tab { LYRICS, STYLE, SKY, DISPLAY, MOLLY, TIKTOK, EXTRA, PERFORMANCE }

    private final ConfigManager configManager;
    private final ModState state;
    private final BuiltInMusicPlayer player;
    private final TikTokLiveController tiktok;
    private Tab currentTab = Tab.DISPLAY;

    public QuasoundSettingsScreen(
        ConfigManager configManager,
        ModState state,
        BuiltInMusicPlayer player,
        TikTokLiveController tiktok
    ) {
        super(Component.translatable("screen.quasound.title"));
        this.configManager = configManager;
        this.state = state;
        this.player = player;
        this.tiktok = tiktok;
    }

    @Override
    protected void init() {
        clearWidgets();
        ModConfig cfg = configManager.get();
        int panelW = 360;
        int panelX = (this.width - panelW) / 2;
        int panelY = 24;

        Tab[] tabs = Tab.values();
        int tabW = panelW / 4;
        for (int i = 0; i < tabs.length; i++) {
            Tab tab = tabs[i];
            int bx = panelX + (i % 4) * tabW;
            int by = panelY + 26 + (i / 4) * 22;
            addRenderableWidget(Button.builder(Component.literal(tab.name()), b -> {
                this.currentTab = tab;
                this.init();
            }).bounds(bx + 2, by, tabW - 4, 20).build());
        }

        int contentY = panelY + 76;
        switch (currentTab) {
            case LYRICS -> {
                addRenderableWidget(Button.builder(Component.literal("Lyrics: " + cfg.lyricsEnabled), b -> {
                    cfg.lyricsEnabled = !cfg.lyricsEnabled;
                    init();
                }).bounds(panelX + 12, contentY, 160, 20).build());
                addRenderableWidget(Button.builder(Component.literal("Style: " + cfg.lyricsStyle), b -> {
                    cfg.lyricsStyle = (cfg.lyricsStyle == ModConfig.LyricsStyleMode.FLOATING)
                        ? ModConfig.LyricsStyleMode.SKY : ModConfig.LyricsStyleMode.FLOATING;
                    init();
                }).bounds(panelX + 184, contentY, 160, 20).build());
                addRenderableWidget(Button.builder(Component.literal("Word by Word: " + cfg.wordByWord), b -> {
                    cfg.wordByWord = !cfg.wordByWord;
                    init();
                }).bounds(panelX + 12, contentY + 26, 160, 20).build());
                addRenderableWidget(Button.builder(Component.literal("Romanize: " + cfg.romanizeJpnKorRusEll), b -> {
                    cfg.romanizeJpnKorRusEll = !cfg.romanizeJpnKorRusEll;
                    init();
                }).bounds(panelX + 184, contentY + 26, 160, 20).build());
            }
            case STYLE -> {
                addRenderableWidget(Button.builder(Component.literal("Preset: " + cfg.colorPreset), b -> {
                    String next = switch (cfg.colorPreset) {
                        case "LAVENDER" -> "NEON_PINK";
                        case "NEON_PINK" -> "MATRIX";
                        case "MATRIX" -> "SAKURA";
                        default -> "LAVENDER";
                    };
                    cfg.applyColorPreset(next);
                    init();
                }).bounds(panelX + 12, contentY, 160, 20).build());
                addRenderableWidget(Button.builder(Component.literal("All Caps: " + cfg.allCaps), b -> {
                    cfg.allCaps = !cfg.allCaps;
                    init();
                }).bounds(panelX + 184, contentY, 160, 20).build());
            }
            case SKY -> {
                addRenderableWidget(Button.builder(Component.literal("Snow Effect: " + cfg.snowEffect), b -> {
                    cfg.snowEffect = !cfg.snowEffect;
                    init();
                }).bounds(panelX + 12, contentY, 160, 20).build());
                addRenderableWidget(Button.builder(Component.literal("Music Reactive Sky: " + cfg.skyReactiveToMusic), b -> {
                    cfg.skyReactiveToMusic = !cfg.skyReactiveToMusic;
                    init();
                }).bounds(panelX + 184, contentY, 160, 20).build());
            }
            case DISPLAY -> {
                addRenderableWidget(Button.builder(Component.literal("Top Bar Mode: " + cfg.topBarMode), b -> {
                    cfg.topBarMode = (cfg.topBarMode == ModConfig.TopBarMode.KARAOKE)
                        ? ModConfig.TopBarMode.SIMPLE : ModConfig.TopBarMode.KARAOKE;
                    init();
                }).bounds(panelX + 12, contentY, 160, 20).build());
                addRenderableWidget(Button.builder(Component.literal("Theme: " + cfg.uiTheme), b -> {
                    cfg.uiTheme = switch (cfg.uiTheme) {
                        case LIQUID_GLASS -> ModConfig.UiTheme.FROSTED_GLASS;
                        case FROSTED_GLASS -> ModConfig.UiTheme.BLACK_BIRD;
                        case BLACK_BIRD -> ModConfig.UiTheme.LIQUID_GLASS;
                    };
                    init();
                }).bounds(panelX + 184, contentY, 160, 20).build());
                addRenderableWidget(Button.builder(Component.literal("Look & Place (HUD)"), b -> {
                    if (this.minecraft != null) {
                        this.minecraft.setScreen(new LookAndPlaceScreen(configManager, state));
                    }
                }).bounds(panelX + 12, contentY + 26, 332, 20).build());
            }
            case MOLLY -> {
                addRenderableWidget(Button.builder(Component.literal("Molly Enabled: " + cfg.mollyEnabled), b -> {
                    cfg.mollyEnabled = !cfg.mollyEnabled;
                    init();
                }).bounds(panelX + 12, contentY, 160, 20).build());
                addRenderableWidget(Button.builder(Component.literal("Model: " + cfg.mollyModel), b -> {
                    ModConfig.MollyModel[] values = ModConfig.MollyModel.values();
                    cfg.mollyModel = values[(cfg.mollyModel.ordinal() + 1) % values.length];
                    init();
                }).bounds(panelX + 184, contentY, 160, 20).build());
            }
            case TIKTOK -> {
                addRenderableWidget(Button.builder(Component.literal("Test Live Mode: " + cfg.tiktokTestLiveMode), b -> {
                    cfg.tiktokTestLiveMode = !cfg.tiktokTestLiveMode;
                    init();
                }).bounds(panelX + 12, contentY, 160, 20).build());
                addRenderableWidget(Button.builder(Component.literal("Trigger Test Gift/Chat"), b -> {
                    tiktok.triggerTestBurst();
                }).bounds(panelX + 184, contentY, 160, 20).build());
            }
            case EXTRA -> {
                addRenderableWidget(Button.builder(Component.literal("Play / Pause"), b -> player.togglePlayPause())
                    .bounds(panelX + 12, contentY, 105, 20).build());
                addRenderableWidget(Button.builder(Component.literal("Next Track"), b -> player.nextTrack())
                    .bounds(panelX + 125, contentY, 105, 20).build());
                addRenderableWidget(Button.builder(Component.literal("Reset Config"), b -> {
                    configManager.resetToDefault();
                    init();
                }).bounds(panelX + 238, contentY, 105, 20).build());
            }
            case PERFORMANCE -> {
                addRenderableWidget(Button.builder(Component.literal("All Off (Max FPS)"), b -> {
                    cfg.applyAllOffMaxFps();
                    init();
                }).bounds(panelX + 12, contentY, 160, 20).build());
                addRenderableWidget(Button.builder(Component.literal("Everything Back On"), b -> {
                    cfg.applyEverythingBackOn();
                    init();
                }).bounds(panelX + 184, contentY, 160, 20).build());
            }
        }

        addRenderableWidget(Button.builder(Component.literal("Save & Close"), b -> onClose())
            .bounds(panelX + 12, panelY + 185, 332, 20).build());
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        ModConfig cfg = configManager.get();
        int panelW = 360;
        int panelH = 215;
        int panelX = (this.width - panelW) / 2;
        int panelY = 24;
        LiquidGlassRenderer.drawGlassPanel(g, panelX, panelY, panelW, panelH, cfg, true);
        g.drawCenteredString(this.font, "QUASOUND // FABRIC 26.2 (" + currentTab.name() + ")", this.width / 2, panelY + 9, 0xFFFFFFFF);
        super.render(g, mouseX, mouseY, partialTick);
    }

    @Override
    public void onClose() {
        configManager.save();
        super.onClose();
    }
}
