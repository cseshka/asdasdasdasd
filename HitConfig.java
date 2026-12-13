package com.hitindicator;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

public class HitConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("hitindicator.json");
    public static HitConfig INSTANCE = new HitConfig();

    /** Позиция HUD: доля свободного места на экране (0..1), не зависит от разрешения. */
    public float x = 0.5f;
    public float y = 0.75f;
    public float scale = 1.0f;
    public float opacity = 1.0f;

    public int colorCritical = HitType.CRITICAL.defaultRgb;
    public int colorSprint = HitType.SPRINT.defaultRgb;
    public int colorNormal = HitType.NORMAL.defaultRgb;

    public int bgColor = 0x000000;
    public float bgOpacity = 0.55f;

    /** Что редактируется в цветовом блоке: 0..2 — типы ударов, 3 — фон. */
    public int getTarget(int idx) {
        return switch (idx) {
            case 0 -> colorCritical;
            case 1 -> colorSprint;
            case 2 -> colorNormal;
            default -> bgColor;
        };
    }

    public void setTarget(int idx, int rgb) {
        rgb &= 0xFFFFFF;
        switch (idx) {
            case 0 -> colorCritical = rgb;
            case 1 -> colorSprint = rgb;
            case 2 -> colorNormal = rgb;
            default -> bgColor = rgb;
        }
    }

    public int color(HitType t) {
        return getTarget(t.ordinal());
    }

    public static void load() {
        try (Reader r = Files.newBufferedReader(FILE)) {
            HitConfig c = GSON.fromJson(r, HitConfig.class);
            if (c != null) INSTANCE = c;
        } catch (Exception ignored) {
            INSTANCE = new HitConfig();
        }
        INSTANCE.clamp();
    }

    public static void save() {
        INSTANCE.clamp();
        try (Writer w = Files.newBufferedWriter(FILE)) {
            GSON.toJson(INSTANCE, w);
        } catch (Exception ignored) {}
    }

    public void clamp() {
        x = Math.max(0f, Math.min(1f, x));
        y = Math.max(0f, Math.min(1f, y));
        scale = Math.max(0.5f, Math.min(3f, scale));
        opacity = Math.max(0.2f, Math.min(1f, opacity));
        bgOpacity = Math.max(0f, Math.min(1f, bgOpacity));
        colorCritical &= 0xFFFFFF;
        colorSprint &= 0xFFFFFF;
        colorNormal &= 0xFFFFFF;
        bgColor &= 0xFFFFFF;
    }

    public void reset() {
        HitConfig d = new HitConfig();
        x = d.x; y = d.y; scale = d.scale; opacity = d.opacity;
        colorCritical = d.colorCritical; colorSprint = d.colorSprint; colorNormal = d.colorNormal;
        bgColor = d.bgColor; bgOpacity = d.bgOpacity;
    }
}
