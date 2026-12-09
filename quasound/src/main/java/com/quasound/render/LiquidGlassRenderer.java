package com.quasound.render;

import com.quasound.config.ModConfig;
import net.minecraft.client.gui.GuiGraphics;

public final class LiquidGlassRenderer {
    private LiquidGlassRenderer() {}

    public static void drawGlassPanel(GuiGraphics g, int x, int y, int w, int h, ModConfig cfg, boolean highlighted) {
        int alpha = Math.max(40, Math.min(235, (int) (cfg.glassOpacity * 255f)));
        int baseRgb = switch (cfg.uiTheme) {
            case BLACK_BIRD -> 0x090A0F;
            case FROSTED_GLASS -> 0x263147;
            case LIQUID_GLASS -> cfg.glassTintHex & 0xFFFFFF;
        };

        int fillColor = (alpha << 24) | baseRgb;
        int topHighlight = (Math.min(255, alpha + 35) << 24) | 0xFFFFFF;
        int borderColor = highlighted
            ? (0xFF000000 | (cfg.glowColor1Hex & 0xFFFFFF))
            : ((Math.min(255, alpha + 50) << 24) | (cfg.glowColor2Hex & 0xFFFFFF));

        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, fillColor);

        if (cfg.uiTheme != ModConfig.UiTheme.BLACK_BIRD) {
            g.fill(x + 2, y + 1, x + w - 2, y + 2, topHighlight);
        }

        g.fill(x + 1, y, x + w - 1, y + 1, borderColor);
        g.fill(x + 1, y + h - 1, x + w - 1, y + h, borderColor);
        g.fill(x, y + 1, x + 1, y + h - 1, borderColor);
        g.fill(x + w - 1, y + 1, x + w, y + h - 1, borderColor);
    }
}
