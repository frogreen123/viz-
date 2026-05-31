package ru.vizclient.core;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.vizclient.hud.ChatOverlayConfig;
import ru.vizclient.hud.DragState;
import ru.vizclient.module.Module;
import ru.vizclient.module.ModuleManager;
import ru.vizclient.module.WorldRenderable;
import ru.vizclient.screen.ClickGuiScreen;
import ru.vizclient.screen.VizTitleScreen;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.regex.Pattern;

public class VizClient implements ClientModInitializer {

    public static final String CLIENT_NAME = "Viz Visuals";
    public static final String CLIENT_VERSION = "1.0";
    public static final String FUNTIME_TAG = "FunTime";
    public static final Logger LOGGER = LoggerFactory.getLogger(CLIENT_NAME);

    private static final Pattern ALT_PATTERN = Pattern.compile("[A-Za-z0-9_]{1,16}");

    public static final List<String> altList = new CopyOnWriteArrayList<>();
    private static Path altsFile;

    public static KeyBinding openMenuKey;

    @Override
    public void onInitializeClient() {
        LOGGER.info("Initializing {} {} for {}...", CLIENT_NAME, CLIENT_VERSION, FUNTIME_TAG);

        Path runDir = MinecraftClient.getInstance().runDirectory.toPath();
        altsFile = runDir.resolve("vizclient_alts.txt");

        ModuleManager.init();
        ConfigManager.init(runDir);
        loadAlts();

        openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.vizclient.menu",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                "category.vizclient"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            ModuleManager.tick();

            while (openMenuKey.wasPressed()) {
                if (client.currentScreen == null) {
                    client.setScreen(new ClickGuiScreen());
                } else if (client.currentScreen instanceof ClickGuiScreen) {
                    client.setScreen(null);
                }
            }
        });

        // HUD drag zone in chat screen
        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            if (!(screen instanceof ChatScreen)) return;
            ScreenMouseEvents.allowMouseClick(screen).register((scr, mouseX, mouseY, button) -> {
                if (button == 0 && mouseX >= ChatOverlayConfig.x && mouseX < ChatOverlayConfig.x + ChatOverlayConfig.width
                        && mouseY >= ChatOverlayConfig.y && mouseY < ChatOverlayConfig.y + ChatOverlayConfig.height) {
                    DragState.draggingOverlay = true;
                    DragState.dragStartX = (int) mouseX - ChatOverlayConfig.x;
                    DragState.dragStartY = (int) mouseY - ChatOverlayConfig.y;
                    return false;
                }
                return true;
            });
            ScreenMouseEvents.beforeMouseRelease(screen).register((scr, mouseX, mouseY, button) -> {
                if (button == 0) DragState.draggingOverlay = false;
            });
        });

        // World render modules (Target ESP, tracers, etc.)
        WorldRenderEvents.LAST.register(context -> {
            for (Module module : ModuleManager.all()) {
                if (module.isEnabled() && module instanceof WorldRenderable renderable) {
                    renderable.renderWorld(context);
                }
            }
        });
    }

    public static void loadAlts() {
        altList.clear();
        if (altsFile == null || !Files.isRegularFile(altsFile)) {
            return;
        }

        try {
            for (String raw : Files.readAllLines(altsFile, StandardCharsets.UTF_8)) {
                String name = sanitizeAlt(raw);
                if (name != null && !altList.contains(name)) {
                    altList.add(name);
                }
            }
        } catch (IOException e) {
            LOGGER.error("Failed to load alts", e);
        }
    }

    public static void saveAlts() {
        if (altsFile == null) {
            return;
        }

        try {
            Files.createDirectories(altsFile.getParent());
            Files.write(altsFile, altList, StandardCharsets.UTF_8);
        } catch (IOException e) {
            LOGGER.error("Failed to save alts", e);
        }
    }

    private static String sanitizeAlt(String raw) {
        if (raw == null) {
            return null;
        }
        String s = raw.trim();
        if (s.isEmpty() || !ALT_PATTERN.matcher(s).matches()) {
            return null;
        }
        return s;
    }

    public static boolean addAlt(String raw) {
        String name = sanitizeAlt(raw);
        if (name == null || altList.contains(name)) {
            return false;
        }
        altList.add(name);
        saveAlts();
        return true;
    }

    public static boolean removeAlt(String name) {
        if (name == null) {
            return false;
        }
        boolean removed = altList.remove(name);
        if (removed) {
            saveAlts();
        }
        return removed;
    }

    public static void notifyEnabled(String moduleName, boolean enabled) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) {
            return;
        }
        String color = enabled ? "§a" : "§c";
        client.player.sendMessage(
                Text.literal("§7[§d" + CLIENT_NAME + "§7] " + color + moduleName + (enabled ? " §aON" : " §cOFF")),
                true
        );
    }
}
