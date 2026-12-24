package com.yourname.yourmod.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import com.yourname.yourmod.ExampleMod;
import dev.architectury.platform.Platform;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

public class ModConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final File CONFIG_FILE = new File(Platform.getConfigFolder().toFile(), ExampleMod.MOD_ID + ".json");

    // These are the actual config values that developers can add to
    public static ConfigData data = new ConfigData();

    public static class ConfigData {
        public boolean enableCustomFeatures = true;
        public int maxPokemonLevel = 100;
        public String discordWebhookUrl = "";
    }

    /**
     * Loads the config file, creating it with default values if it doesn't exist.
     * If the file is unreadable or invalid, the current values are kept and the file is left untouched.
     *
     * @return true if the config was loaded or created, false if it failed (the reason is logged)
     */
    public static boolean load() {
        if (!CONFIG_FILE.exists()) {
            return save(); // Create a new default config if it doesn't exist
        }

        try (FileReader reader = new FileReader(CONFIG_FILE)) {
            ConfigData loaded = GSON.fromJson(reader, ConfigData.class);
            if (loaded == null) { // Gson returns null for an empty file
                throw new JsonParseException("Config file is empty");
            }
            data = loaded;
            return true;
        } catch (IOException | JsonParseException e) {
            ExampleMod.LOGGER.error("Failed to load config file {}, keeping the current values!", CONFIG_FILE, e);
            return false;
        }
    }

    public static boolean save() {
        try (FileWriter writer = new FileWriter(CONFIG_FILE)) {
            GSON.toJson(data, writer);
            return true;
        } catch (IOException e) {
            ExampleMod.LOGGER.error("Failed to save config file!", e);
            return false;
        }
    }
}