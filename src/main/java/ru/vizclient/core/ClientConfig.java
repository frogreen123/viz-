package ru.vizclient.core;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import ru.vizclient.module.Module;
import ru.vizclient.module.ModuleManager;
import ru.vizclient.module.setting.Setting;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class ClientConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static Path configFile;

    private ClientConfig() {
    }

    public static void init(Path runDir) {
        configFile = runDir.resolve("vizclient_config.json");
        load();
    }

    public static void load() {
        if (configFile == null || !Files.isRegularFile(configFile)) {
            return;
        }

        try (Reader reader = Files.newBufferedReader(configFile, StandardCharsets.UTF_8)) {
            JsonObject root = GSON.fromJson(reader, JsonObject.class);
            if (root == null || !root.has("modules")) {
                return;
            }

            JsonObject modules = root.getAsJsonObject("modules");
            for (Module module : ModuleManager.all()) {
                if (modules.has(module.getName())) {
                    JsonElement moduleElement = modules.get(module.getName());
                    if (moduleElement.isJsonPrimitive()) {
                        module.setEnabled(moduleElement.getAsBoolean());
                        continue;
                    }
                    if (!moduleElement.isJsonObject()) {
                        continue;
                    }
                    JsonObject moduleData = moduleElement.getAsJsonObject();
                    if (moduleData.has("enabled")) {
                        module.setEnabled(moduleData.get("enabled").getAsBoolean());
                    }
                    if (moduleData.has("settings") && moduleData.get("settings").isJsonObject()) {
                        JsonObject settings = moduleData.getAsJsonObject("settings");
                        for (String key : settings.keySet()) {
                            JsonElement value = settings.get(key);
                            if (value.isJsonPrimitive()) {
                                if (value.getAsJsonPrimitive().isBoolean()) {
                                    module.loadSetting(key, value.getAsBoolean());
                                } else if (value.getAsJsonPrimitive().isNumber()) {
                                    module.loadSetting(key, value.getAsDouble());
                                } else if (value.getAsJsonPrimitive().isString()) {
                                    module.loadSetting(key, value.getAsString());
                                }
                            }
                        }
                    }
                }
            }
        } catch (IOException e) {
            VizClient.LOGGER.error("Failed to load config", e);
        }
    }

    public static void save() {
        if (configFile == null) {
            return;
        }

        try {
            Files.createDirectories(configFile.getParent());
            JsonObject root = new JsonObject();
            JsonObject modules = new JsonObject();
            for (Module module : ModuleManager.all()) {
                JsonObject moduleData = new JsonObject();
                moduleData.addProperty("enabled", module.isEnabled());
                JsonObject settings = new JsonObject();
                for (Setting<?> setting : module.getSettings()) {
                    Object savedValue = setting.save();
                    if (savedValue instanceof Boolean bool) {
                        settings.addProperty(setting.getKey(), bool);
                    } else if (savedValue instanceof Number number) {
                        settings.addProperty(setting.getKey(), number);
                    } else if (savedValue instanceof String string) {
                        settings.addProperty(setting.getKey(), string);
                    }
                }
                moduleData.add("settings", settings);
                modules.add(module.getName(), moduleData);
            }
            root.add("modules", modules);
            Files.writeString(configFile, GSON.toJson(root), StandardCharsets.UTF_8);
        } catch (IOException e) {
            VizClient.LOGGER.error("Failed to save config", e);
        }
    }
}
