package com.hitindicator;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;

/** Редактор HUD: перетаскивай мышью, настраивай размер и прозрачность. */
public class HitConfigScreen extends Screen {
    private boolean dragging;
    private double grabX, grabY;
    private HitType previewType = HitType.NORMAL;
    private long lastSwitch = System.currentTimeMillis();

    public HitConfigScreen() {
        super(Text.literal("Hit Indicator"));
    }

    @Override
    protected void init() {
        int cx = width / 2;
        int y = height / 2 - 40;
        addDrawableChild(new ValueSlider(cx - 100, y, 200, 20, "Размер", HitConfig.INSTANCE.scale, 0.5, 3.0,
                v -> HitConfig.INSTANCE.scale = (float) v));
        addDrawableChild(new ValueSlider(cx - 100, y + 24, 200, 20, "Прозрачность", HitConfig.INSTANCE.opacity, 0.2, 1.0,
                v -> HitConfig.INSTANCE.opacity = (float) v));
        addDrawableChild(ButtonWidget.builder(Text.literal("Сбросить"), b -> {
            HitConfig.INSTANCE.reset();
            clearAndInit();
        }).dimensions(cx - 100, y + 48, 98, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Готово"), b -> close())
                .dimensions(cx + 2, y + 48, 98, 20).build());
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
        ctx.drawCenteredTextWithShadow(textRenderer, "Перетащи индикатор мышью", width / 2, 12, 0xFFFFFFFF);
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
        private final java.util.function.DoubleConsumer setter;

        ValueSlider(int x, int y, int w, int h, String name, double current, double min, double max,
                    java.util.function.DoubleConsumer setter) {
            super(x, y, w, h, Text.empty(), (current - min) / (max - min));
            this.name = name;
            this.min = min;
            this.max = max;
            this.setter = setter;
            updateMessage();
        }

        private double real() {
            return min + value * (max - min);
        }

        @Override
        protected void updateMessage() {
            setMessage(Text.literal(name + ": " + Math.round(real() * 100) + "%"));
        }

        @Override
        protected void applyValue() {
            setter.accept(real());
        }
    }
}
