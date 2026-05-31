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
import java.util.ArrayList;
import java.util.List;

public final class ConfigManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static Path configsDir;
    private static String currentProfile = "default";

    private ConfigManager() {}

    public static void init(Path runDir) {
        configsDir = runDir.resolve("vizconfigs");
        try { Files.createDirectories(configsDir); } catch (IOException ignored) {}
        Path lastProfile = runDir.resolve("vizclient_last_profile.txt");
        if (Files.isRegularFile(lastProfile)) {
            try { currentProfile = Files.readString(lastProfile, StandardCharsets.UTF_8).trim(); }
            catch (IOException ignored) {}
        }
        save(); // ensure current profile exists
    }

    public static String getCurrentProfile() { return currentProfile; }

    public static void setCurrentProfile(String name) {
        if (name == null || name.isBlank() || name.contains("/") || name.contains("\\") || name.contains("..")) return;
        currentProfile = name;
        Path runDir = configsDir.getParent();
        if (runDir != null) {
            try { Files.writeString(runDir.resolve("vizclient_last_profile.txt"), name, StandardCharsets.UTF_8); }
            catch (IOException ignored) {}
        }
    }

    public static List<String> listProfiles() {
        List<String> profiles = new ArrayList<>();
        if (configsDir == null || !Files.isDirectory(configsDir)) return profiles;
        try (var stream = Files.list(configsDir)) {
            stream.filter(p -> p.toString().endsWith(".json")).forEach(p -> {
                String name = p.getFileName().toString();
                profiles.add(name.substring(0, name.length() - 5));
            });
        } catch (IOException ignored) {}
        if (!profiles.contains("default")) {
            profiles.add(0, "default");
        }
        return profiles;
    }

    public static void save() {
        if (configsDir == null) return;
        Path file = configsDir.resolve(currentProfile + ".json");
        try {
            Files.createDirectories(configsDir);
            JsonObject root = new JsonObject();
            JsonObject modules = new JsonObject();
            for (Module module : ModuleManager.all()) {
                JsonObject moduleData = new JsonObject();
                moduleData.addProperty("enabled", module.isEnabled());
                JsonObject settings = new JsonObject();
                for (Setting<?> setting : module.getSettings()) {
                    Object savedValue = setting.save();
                    if (savedValue instanceof Boolean bool) settings.addProperty(setting.getKey(), bool);
                    else if (savedValue instanceof Number number) settings.addProperty(setting.getKey(), number);
                    else if (savedValue instanceof String string) settings.addProperty(setting.getKey(), string);
                }
                moduleData.add("settings", settings);
                modules.add(module.getName(), moduleData);
            }
            root.add("modules", modules);
            Files.writeString(file, GSON.toJson(root), StandardCharsets.UTF_8);
        } catch (IOException e) {
            VizClient.LOGGER.error("Failed to save config profile '{}'", currentProfile, e);
        }
    }

    public static void load() {
        if (configsDir == null) return;
        Path file = configsDir.resolve(currentProfile + ".json");
        if (!Files.isRegularFile(file)) { save(); return; }
        try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            JsonObject root = GSON.fromJson(reader, JsonObject.class);
            if (root == null || !root.has("modules")) return;
            JsonObject modules = root.getAsJsonObject("modules");
            for (Module module : ModuleManager.all()) {
                if (!modules.has(module.getName())) continue;
                JsonElement moduleElement = modules.get(module.getName());
                if (moduleElement.isJsonPrimitive()) {
                    module.setEnabled(moduleElement.getAsBoolean());
                    continue;
                }
                if (!moduleElement.isJsonObject()) continue;
                JsonObject moduleData = moduleElement.getAsJsonObject();
                if (moduleData.has("enabled")) module.setEnabled(moduleData.get("enabled").getAsBoolean());
                if (moduleData.has("settings") && moduleData.get("settings").isJsonObject()) {
                    JsonObject settings = moduleData.getAsJsonObject("settings");
                    for (String key : settings.keySet()) {
                        JsonElement value = settings.get(key);
                        if (value.isJsonPrimitive()) {
                            if (value.getAsJsonPrimitive().isBoolean()) module.loadSetting(key, value.getAsBoolean());
                            else if (value.getAsJsonPrimitive().isNumber()) module.loadSetting(key, value.getAsDouble());
                            else if (value.getAsJsonPrimitive().isString()) module.loadSetting(key, value.getAsString());
                        }
                    }
                }
            }
        } catch (IOException e) {
            VizClient.LOGGER.error("Failed to load config profile '{}'", currentProfile, e);
        }
    }

    public static void loadProfile(String name) {
        setCurrentProfile(name);
        load();
    }

    public static void deleteProfile(String name) {
        if ("default".equals(name)) return;
        Path file = configsDir.resolve(name + ".json");
        try { Files.deleteIfExists(file); } catch (IOException ignored) {}
    }
}
