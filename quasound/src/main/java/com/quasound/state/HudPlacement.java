package com.quasound.state;

public class HudPlacement {
    public float xRatio;
    public float yRatio;
    public float scale;
    public boolean visible;

    public HudPlacement() {
        this(0.5f, 0.05f, 1.0f, true);
    }

    public HudPlacement(float xRatio, float yRatio, float scale, boolean visible) {
        this.xRatio = clamp01(xRatio);
        this.yRatio = clamp01(yRatio);
        this.scale = clampScale(scale);
        this.visible = visible;
    }

    public void adjustScale(float delta) {
        this.scale = clampScale(this.scale + delta);
    }

    public void setPositionRatio(float xRatio, float yRatio) {
        this.xRatio = clamp01(xRatio);
        this.yRatio = clamp01(yRatio);
    }

    public HudPlacement copy() {
        return new HudPlacement(xRatio, yRatio, scale, visible);
    }

    private static float clamp01(float v) {
        return Math.max(0.0f, Math.min(1.0f, v));
    }

    private static float clampScale(float v) {
        return Math.max(0.4f, Math.min(3.0f, v));
    }
}
