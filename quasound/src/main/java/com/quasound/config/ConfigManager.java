package com.quasound.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonSyntaxException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class ConfigManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private final Path configPath;
    private ModConfig config;

    public ConfigManager(Path configDir) {
        this.configPath = configDir.resolve("quasound.json");
        this.config = new ModConfig();
    }

    public ModConfig get() {
        return config;
    }

    public void load() {
        if (!Files.exists(configPath)) {
            this.config = new ModConfig();
            save();
            return;
        }
        try {
            String raw = Files.readString(configPath, StandardCharsets.UTF_8);
            ModConfig parsed = GSON.fromJson(raw, ModConfig.class);
            this.config = (parsed != null) ? parsed : new ModConfig();
            this.config.ensureNonNullPlacements();
        } catch (IOException | JsonSyntaxException e) {
            this.config = new ModConfig();
        }
    }

    public void save() {
        try {
            Files.createDirectories(configPath.getParent());
            Files.writeString(configPath, GSON.toJson(config), StandardCharsets.UTF_8);
        } catch (IOException ignored) {
        }
    }

    public void resetToDefault() {
        this.config = new ModConfig();
        save();
    }

    public String exportProfileJson() {
        return GSON.toJson(config);
    }

    public boolean importProfileJson(String json) {
        if (json == null || json.isBlank()) return false;
        try {
            ModConfig imported = GSON.fromJson(json, ModConfig.class);
            if (imported == null) return false;
            imported.ensureNonNullPlacements();
            this.config = imported;
            save();
            return true;
        } catch (JsonSyntaxException e) {
            return false;
        }
    }
}
