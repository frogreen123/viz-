package ru.vizclient.module.impl;

import ru.vizclient.module.Category;
import ru.vizclient.module.Module;
import ru.vizclient.module.ModuleManager;
import ru.vizclient.module.setting.BoolSetting;

public class RemovalsModule extends Module {
    private final BoolSetting noBossBar = registerSetting(new BoolSetting("noBossBar", "Remove Boss Bar", false));
    private final BoolSetting noScoreboard = registerSetting(new BoolSetting("noScoreboard", "Remove Scoreboard", false));
    private final BoolSetting noChat = registerSetting(new BoolSetting("noChat", "Remove Chat", false));
    private final BoolSetting noHotbar = registerSetting(new BoolSetting("noHotbar", "Remove Hotbar", false));
    private final BoolSetting noCrosshair = registerSetting(new BoolSetting("noCrosshair", "Remove Crosshair", false));
    private final BoolSetting noPlayerList = registerSetting(new BoolSetting("noPlayerList", "Remove Player List", false));
    private final BoolSetting noPotionOverlay = registerSetting(new BoolSetting("noPotionOverlay", "Remove Potion Overlay", false));
    private final BoolSetting noTitle = registerSetting(new BoolSetting("noTitle", "Remove Title/Subtitle", false));
    private final BoolSetting noVignette = registerSetting(new BoolSetting("noVignette", "Remove Vignette", false));

    public RemovalsModule() {
        super("Removals", "Убирает элементы интерфейса", Category.CLIENT);
    }

    public static boolean enabled(String key) {
        Module mod = ModuleManager.get("Removals");
        if (!(mod instanceof RemovalsModule r) || !r.isEnabled()) return false;
        return switch (key) {
            case "bossBar" -> r.noBossBar.get();
            case "scoreboard" -> r.noScoreboard.get();
            case "chat" -> r.noChat.get();
            case "hotbar" -> r.noHotbar.get();
            case "crosshair" -> r.noCrosshair.get();
            case "playerList" -> r.noPlayerList.get();
            case "potionOverlay" -> r.noPotionOverlay.get();
            case "title" -> r.noTitle.get();
            case "vignette" -> r.noVignette.get();
            default -> false;
        };
    }
}
