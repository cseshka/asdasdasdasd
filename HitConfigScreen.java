package com.hitindicator;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;

import java.util.function.DoubleConsumer;

/** Редактор HUD: перетаскивай мышью, настраивай размер, прозрачность, цвета и фон. */
public class HitConfigScreen extends Screen {
    private static final String[] TARGET_NAMES = {"CRITICAL", "SPRINT", "NORMAL", "Фон"};

    private boolean dragging;
    private double grabX, grabY;
    private HitType previewType = HitType.NORMAL;
    private long lastSwitch = System.currentTimeMillis();
    private int target = 0; // что красим: 0..2 типы, 3 фон

    public HitConfigScreen() {
        super(Text.literal("Hit Indicator"));
    }

    @Override
    protected void init() {
        HitConfig cfg = HitConfig.INSTANCE;
        int cx = width / 2;
        int y = 28;
        int step = 22;
        int w = 200;
        int x = cx - w / 2;

        addDrawableChild(new ValueSlider(x, y, w, 20, "Размер", cfg.scale, 0.5, 3.0, true,
                v -> HitConfig.INSTANCE.scale = (float) v));
        y += step;
        addDrawableChild(new ValueSlider(x, y, w, 20, "Прозрачность", cfg.opacity, 0.2, 1.0, true,
                v -> HitConfig.INSTANCE.opacity = (float) v));
        y += step;
        addDrawableChild(new ValueSlider(x, y, w, 20, "Прозрачность фона", cfg.bgOpacity, 0.0, 1.0, true,
                v -> HitConfig.INSTANCE.bgOpacity = (float) v));
        y += step + 4;

        addDrawableChild(ButtonWidget.builder(Text.literal("Настроить цвет: " + TARGET_NAMES[target]), b -> {
            target = (target + 1) % TARGET_NAMES.length;
            clearAndInit();
        }).dimensions(x, y, w, 20).build());
        y += step;

        int rgb = cfg.getTarget(target);
        addDrawableChild(channelSlider(x, y, w, "R", 16, rgb));
        y += step;
        addDrawableChild(channelSlider(x, y, w, "G", 8, rgb));
        y += step;
        addDrawableChild(channelSlider(x, y, w, "B", 0, rgb));
        y += step + 4;

        addDrawableChild(ButtonWidget.builder(Text.literal("Сбросить всё"), b -> {
            HitConfig.INSTANCE.reset();
            clearAndInit();
        }).dimensions(x, y, 98, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Готово"), b -> close())
                .dimensions(x + 102, y, 98, 20).build());
    }

    private ValueSlider channelSlider(int x, int y, int w, String name, int shift, int rgb) {
        final int tgt = target;
        return new ValueSlider(x, y, w, 20, name, (rgb >> shift) & 0xFF, 0, 255, false, v -> {
            int cur = HitConfig.INSTANCE.getTarget(tgt);
            cur = (cur & ~(0xFF << shift)) | (((int) Math.round(v)) << shift);
            HitConfig.INSTANCE.setTarget(tgt, cur);
        });
    }

    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fill(0, 0, width, height, 0x88000000);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        // в редакторе циклически показываем все три типа, чтобы видеть анимацию
        long now = System.currentTimeMillis();
        if (now - lastSwitch > 1200) {
            HitType[] v = HitType.values();
            previewType = v[(previewType.ordinal() + 1) % v.length];
            lastSwitch = now;
        }
        HitHud.render(ctx, delta, previewType);
        ctx.drawCenteredTextWithShadow(textRenderer, "Перетащи индикатор мышью", width / 2, 10, 0xFFFFFFFF);
    }

    private boolean overHud(double mx, double my) {
        int x = HitHud.originX(width), y = HitHud.originY(height);
        return mx >= x - 3 && mx <= x + HitHud.pixelW() + 3 && my >= y - 3 && my <= y + HitHud.pixelH() + 3;
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (super.mouseClicked(click, doubled)) return true;
        if (click.button() == 0 && overHud(click.x(), click.y())) {
            dragging = true;
            grabX = click.x() - HitHud.originX(width);
            grabY = click.y() - HitHud.originY(height);
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseDragged(Click click, double dx, double dy) {
        if (dragging) {
            int freeX = Math.max(1, width - HitHud.pixelW());
            int freeY = Math.max(1, height - HitHud.pixelH());
            HitConfig.INSTANCE.x = (float) ((click.x() - grabX) / freeX);
            HitConfig.INSTANCE.y = (float) ((click.y() - grabY) / freeY);
            HitConfig.INSTANCE.clamp();
            return true;
        }
        return super.mouseDragged(click, dx, dy);
    }

    @Override
    public boolean mouseReleased(Click click) {
        dragging = false;
        return super.mouseReleased(click);
    }

    @Override
    public void removed() {
        HitConfig.save();
    }

    private static class ValueSlider extends SliderWidget {
        private final String name;
        private final double min, max;
        private final boolean percent;
        private final DoubleConsumer setter;

        ValueSlider(int x, int y, int w, int h, String name, double current, double min, double max,
                    boolean percent, DoubleConsumer setter) {
            super(x, y, w, h, Text.empty(), (current - min) / (max - min));
            this.name = name;
            this.min = min;
            this.max = max;
            this.percent = percent;
            this.setter = setter;
            updateMessage();
        }

        private double real() {
            return min + value * (max - min);
        }

        @Override
        protected void updateMessage() {
            String v = percent ? Math.round(real() * 100) + "%" : String.valueOf(Math.round(real()));
            setMessage(Text.literal(name + ": " + v));
        }

        @Override
        protected void applyValue() {
            setter.accept(real());
        }
    }
}
