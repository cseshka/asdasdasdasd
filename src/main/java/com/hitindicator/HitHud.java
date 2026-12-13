package com.hitindicator;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;

public final class HitHud {
    private HitHud() {}

    public static final int BOX_W = 52, BOX_H = 14, GAP = 3, BAR_H = 3;
    public static final int WIDTH = BOX_W * 3 + GAP * 2;
    public static final int HEIGHT = BOX_H + 2 + BAR_H;

    private static final float DIM = 0.22f;
    // текущая яркость каждого индикатора (для плавной анимации)
    private static final float[] level = {DIM, DIM, DIM};
    private static float shownCooldown = 1f;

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
        float cd;
        if (previewActive != null) {
            active = previewActive;
            cd = 1f;
        } else {
            if (p == null || p.isSpectator()) return;
            active = HitState.current(p);
            cd = HitState.cooldown(p);
        }

        // плавная анимация (экспоненциальное сглаживание, ~100 мс)
        float k = 1f - (float) Math.exp(-deltaTicks * 0.05 * 22.0);
        for (HitType t : HitType.values()) {
            float target = (t == active) ? 1f : DIM;
            level[t.ordinal()] += (target - level[t.ordinal()]) * k;
        }
        shownCooldown += (cd - shownCooldown) * Math.min(1f, k * 1.5f);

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
            drawBox(ctx, tr, t, bx, 0, b, cfg.opacity);
        }

        // полоска перезарядки атаки
        int barY = BOX_H + 2;
        ctx.fill(0, barY, WIDTH, barY + BAR_H, argb(0.45f * cfg.opacity, 0x000000));
        int fill = Math.round(WIDTH * Math.max(0f, Math.min(1f, shownCooldown)));
        int barColor = shownCooldown > HitState.READY ? 0xFFFFFF : 0x9A9A9A;
        ctx.fill(0, barY, fill, barY + BAR_H, argb(0.9f * cfg.opacity, barColor));

        ctx.getMatrices().popMatrix();
    }

    private static void drawBox(DrawContext ctx, TextRenderer tr, HitType t, int x, int y, float b, float op) {
        float glow = (b - DIM) / (1f - DIM); // 0..1 — насколько «горит»
        // свечение вокруг активного
        if (glow > 0.02f) {
            ctx.fill(x - 2, y - 2, x + BOX_W + 2, y + BOX_H + 2, argb(0.18f * glow * op, t.rgb));
            ctx.fill(x - 1, y - 1, x + BOX_W + 1, y + BOX_H + 1, argb(0.35f * glow * op, t.rgb));
        }
        // фон
        ctx.fill(x, y, x + BOX_W, y + BOX_H, argb((0.35f + 0.45f * glow) * op, scale(t.rgb, 0.25f + 0.45f * glow)));
        // рамка
        int border = argb((0.35f + 0.65f * glow) * op, scale(t.rgb, 0.4f + 0.6f * b));
        ctx.fill(x, y, x + BOX_W, y + 1, border);
        ctx.fill(x, y + BOX_H - 1, x + BOX_W, y + BOX_H, border);
        ctx.fill(x, y, x + 1, y + BOX_H, border);
        ctx.fill(x + BOX_W - 1, y, x + BOX_W, y + BOX_H, border);
        // текст
        int tw = tr.getWidth(t.label);
        int tx = x + (BOX_W - tw) / 2;
        int ty = y + (BOX_H - 8) / 2 + 1;
        int textColor = argb(Math.max(0.25f, b) * op, scale(t.rgb, 0.45f + 0.55f * b + 0.35f * glow));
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
