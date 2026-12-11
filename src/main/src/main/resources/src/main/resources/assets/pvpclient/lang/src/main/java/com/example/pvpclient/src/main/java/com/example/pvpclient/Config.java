package com.example.pvpclient;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Saves module toggles and accent colour to config/pvpclient.json. */
public final class Config {
    public static final int[] ACCENTS = {0xFFFFFFFF, 0xFFC08CFF, 0xFF55FFFF, 0xFFFF5555, 0xFF55FF55, 0xFFFFAA00};
    public static final String[] ACCENT_NAMES = {"White", "Purple", "Aqua", "Red", "Green", "Orange"};

    public static int accentIndex = 1;

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private Config() {}

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("pvpclient.json");
    }

    public static int accent() {
        return ACCENTS[accentIndex];
    }

    public static void load() {
        Path p = file();
        if (!Files.exists(p)) {
            save();
            return;
        }
        try {
            JsonObject o = JsonParser.parseString(Files.readString(p)).getAsJsonObject();
            for (Module m : Module.values()) {
                if (o.has(m.name())) m.enabled = o.get(m.name()).getAsBoolean();
            }
            if (o.has("accent")) {
                accentIndex = Math.floorMod(o.get("accent").getAsInt(), ACCENTS.length);
            }
            if (o.has("hudEnabled")) PvpClient.hudEnabled = o.get("hudEnabled").getAsBoolean();
        } catch (Exception e) {
            System.err.println("[PvpClient] Could not read config, using defaults: " + e);
        }
    }

    public static void save() {
        JsonObject o = new JsonObject();
        for (Module m : Module.values()) o.addProperty(m.name(), m.enabled);
        o.addProperty("accent", accentIndex);
        o.addProperty("hudEnabled", PvpClient.hudEnabled);
        try {
            Files.writeString(file(), GSON.toJson(o));
        } catch (IOException e) {
            System.err.println("[PvpClient] Could not save config: " + e);
        }
    }
}
