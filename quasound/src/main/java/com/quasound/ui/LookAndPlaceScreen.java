package com.quasound.ui;

import com.quasound.config.ConfigManager;
import com.quasound.render.LiquidGlassRenderer;
import com.quasound.state.HudElementId;
import com.quasound.state.HudPlacement;
import com.quasound.state.ModState;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class LookAndPlaceScreen extends Screen {
    private final ConfigManager configManager;
    private final ModState state;
    private boolean dragging = false;

    public LookAndPlaceScreen(ConfigManager configManager, ModState state) {
        super(Component.translatable("screen.quasound.layout"));
        this.configManager = configManager;
        this.state = state;
    }

    @Override
    protected void init() {
        state.layoutEditMode = true;
        addRenderableWidget(Button.builder(Component.literal("Toggle Visible"), btn -> {
            HudElementId sel = state.selectedHudElement;
            if (sel != null) {
                HudPlacement p = configManager.get().placements.get(sel);
                if (p != null) p.visible = !p.visible;
            }
        }).bounds(this.width / 2 - 110, this.height - 28, 105, 20).build());

        addRenderableWidget(Button.builder(Component.literal("Save & Exit"), btn -> onClose())
            .bounds(this.width / 2 + 5, this.height - 28, 105, 20).build());
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        LiquidGlassRenderer.drawGlassPanel(g, this.width / 2 - 150, 6, 300, 22, configManager.get(), true);
        String active = state.selectedHudElement != null ? state.selectedHudElement.getDisplayName() : "None";
        g.drawCenteredString(this.font, "Look & Place | Selected: " + active + " (Drag: Move, Scroll: Scale)", this.width / 2, 13, 0xFFFFFFFF);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (super.mouseClicked(mouseX, mouseY, button)) return true;
        if (button == 0) {
            HudElementId nearest = findNearestElement(mouseX, mouseY);
            if (nearest != null) {
                state.selectedHudElement = nearest;
                dragging = true;
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (dragging && state.selectedHudElement != null && this.width > 0 && this.height > 0) {
            HudPlacement p = configManager.get().placements.get(state.selectedHudElement);
            if (p != null) {
                p.setPositionRatio((float) (mouseX / this.width), (float) (mouseY / this.height));
                return true;
            }
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        dragging = false;
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (state.selectedHudElement != null) {
            HudPlacement p = configManager.get().placements.get(state.selectedHudElement);
            if (p != null) {
                p.adjustScale((float) (scrollY * 0.05));
                return true;
            }
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    private HudElementId findNearestElement(double mouseX, double mouseY) {
        HudElementId best = null;
        double bestDist = 90.0;
        for (HudElementId id : HudElementId.values()) {
            HudPlacement p = configManager.get().placements.get(id);
            if (p == null) continue;
            double px = p.xRatio * this.width;
            double py = p.yRatio * this.height;
            double dist = Math.hypot(mouseX - px, mouseY - py);
            if (dist < bestDist) {
                bestDist = dist;
                best = id;
            }
        }
        return best;
    }

    @Override
    public void onClose() {
        state.layoutEditMode = false;
        configManager.save();
        super.onClose();
    }
}
