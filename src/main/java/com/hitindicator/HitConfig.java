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
    }

    public void reset() {
        x = 0.5f; y = 0.75f; scale = 1f; opacity = 1f;
    }
}
