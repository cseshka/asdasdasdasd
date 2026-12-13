package com.hitindicator;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;

public final class HitHud {
    private HitHud() {}

    public static final int BOX_W = 52, BOX_H = 14, GAP = 3;
    public static final int WIDTH = BOX_W * 3 + GAP * 2;
    public static final int HEIGHT = BOX_H;

    private static final float DIM = 0.22f;
    // текущая яркость каждого индикатора (для плавной анимации)
    private static final float[] level = {DIM, DIM, DIM};

    public static int pixelW() { return Math.round(WIDTH * HitConfig.INSTANCE.scale); }
    public static int pixelH() { return Math.round(HEIGHT * HitConfig.INSTANCE.scale); }

    public static int originX(int screenW) {
        return Math.round(HitConfig.INSTANCE.x * Math.max(0, screenW - pixelW()));
    }

    public static int originY(int screenH) {
        return Math.round(HitConfig.INSTANCE.y * Math.max(0, screenH - pixelH()));
    }

    /** previewActive != null — режим редактора: показываем эту подсветку вместо реальной. */
    public static void render(DrawContext ctx, float deltaTicks, HitType previewActive) {
        MinecraftClient mc = MinecraftClient.getInstance();
        ClientPlayerEntity p = mc.player;
        HitType active;
        if (previewActive != null) {
            active = previewActive;
        } else {
            if (p == null || p.isSpectator()) return;
            active = HitState.current(p);
        }

        // плавная анимация (экспоненциальное сглаживание, ~100 мс)
        float k = 1f - (float) Math.exp(-deltaTicks * 0.05 * 22.0);
        for (HitType t : HitType.values()) {
            float target = (t == active) ? 1f : DIM;
            level[t.ordinal()] += (target - level[t.ordinal()]) * k;
        }

        HitConfig cfg = HitConfig.INSTANCE;
        int sw = ctx.getScaledWindowWidth();
        int sh = ctx.getScaledWindowHeight();
        TextRenderer tr = mc.textRenderer;

        ctx.getMatrices().pushMatrix();
        ctx.getMatrices().translate(originX(sw), originY(sh));
        ctx.getMatrices().scale(cfg.scale, cfg.scale);

        for (HitType t : HitType.values()) {
            float b = level[t.ordinal()];
            int bx = t.ordinal() * (BOX_W + GAP);
            drawBox(ctx, tr, cfg, t, bx, 0, b);
        }

        ctx.getMatrices().popMatrix();
    }

    private static void drawBox(DrawContext ctx, TextRenderer tr, HitConfig cfg, HitType t, int x, int y, float b) {
        float op = cfg.opacity;
        int rgb = cfg.color(t);
        float glow = (b - DIM) / (1f - DIM); // 0..1 — насколько «горит»

        // свечение вокруг активного
        if (glow > 0.02f) {
            ctx.fill(x - 2, y - 2, x + BOX_W + 2, y + BOX_H + 2, argb(0.18f * glow * op, rgb));
            ctx.fill(x - 1, y - 1, x + BOX_W + 1, y + BOX_H + 1, argb(0.35f * glow * op, rgb));
        }
        // фон (цвет и прозрачность настраиваются)
        ctx.fill(x, y, x + BOX_W, y + BOX_H, argb(cfg.bgOpacity * op, cfg.bgColor));
        // окраска фона цветом удара — сильнее у активного
        ctx.fill(x, y, x + BOX_W, y + BOX_H, argb((0.08f + 0.40f * glow) * op, rgb));
        // рамка
        int border = argb((0.35f + 0.65f * glow) * op, scale(rgb, 0.4f + 0.6f * b));
        ctx.fill(x, y, x + BOX_W, y + 1, border);
        ctx.fill(x, y + BOX_H - 1, x + BOX_W, y + BOX_H, border);
        ctx.fill(x, y, x + 1, y + BOX_H, border);
        ctx.fill(x + BOX_W - 1, y, x + BOX_W, y + BOX_H, border);
        // текст
        int tw = tr.getWidth(t.label);
        int tx = x + (BOX_W - tw) / 2;
        int ty = y + (BOX_H - 8) / 2 + 1;
        int textColor = argb(Math.max(0.6f, b) * op, scale(rgb, 0.45f + 0.55f * b + 0.35f * glow));
        ctx.drawText(tr, t.label, tx, ty, textColor, glow > 0.5f);
    }

    private static int scale(int rgb, float f) {
        f = Math.max(0f, Math.min(1f, f));
        int r = (int) (((rgb >> 16) & 0xFF) * f);
        int g = (int) (((rgb >> 8) & 0xFF) * f);
        int bl = (int) ((rgb & 0xFF) * f);
        return (r << 16) | (g << 8) | bl;
    }

    private static int argb(float a, int rgb) {
        int ai = Math.max(0, Math.min(255, Math.round(a * 255f)));
        return (ai << 24) | (rgb & 0xFFFFFF);
    }
}
