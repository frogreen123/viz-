package ru.vizclient.module.impl;

import org.lwjgl.glfw.GLFW;
import ru.vizclient.module.Category;
import ru.vizclient.module.Module;
import ru.vizclient.module.setting.BoolSetting;
import ru.vizclient.module.setting.NumberSetting;

import java.util.ArrayDeque;
import java.util.Deque;

public class HudModule extends Module {
    private final BoolSetting fps = registerSetting(new BoolSetting("fps", "FPS", true));
    private final BoolSetting ping = registerSetting(new BoolSetting("ping", "Ping", true));
    private final BoolSetting clock = registerSetting(new BoolSetting("clock", "Clock", true));
    private final BoolSetting health = registerSetting(new BoolSetting("health", "Health", true));
    private final BoolSetting armor = registerSetting(new BoolSetting("armor", "Armor", true));
    private final BoolSetting coordinates = registerSetting(new BoolSetting("coordinates", "Coordinates", true));
    private final BoolSetting speedometer = registerSetting(new BoolSetting("speedometer", "Speedometer", true));
    private final BoolSetting direction = registerSetting(new BoolSetting("direction", "Direction", true));
    private final BoolSetting cps = registerSetting(new BoolSetting("cps", "CPS", true));
    private final BoolSetting reach = registerSetting(new BoolSetting("reach", "Reach", true));
    private final BoolSetting combo = registerSetting(new BoolSetting("combo", "Combo", true));
    private final BoolSetting totem = registerSetting(new BoolSetting("totem", "Totem Count", true));
    private final BoolSetting gapple = registerSetting(new BoolSetting("gapple", "Gapple Count", true));
    private final BoolSetting biome = registerSetting(new BoolSetting("biome", "Biome", true));
    private final BoolSetting serverInfo = registerSetting(new BoolSetting("serverInfo", "Server Info", true));
    private final BoolSetting potions = registerSetting(new BoolSetting("potions", "Potions", true));
    private final BoolSetting targetHud = registerSetting(new BoolSetting("targetHud", "Target HUD", true));
    private final BoolSetting moduleList = registerSetting(new BoolSetting("moduleList", "Module List", true));
    private final BoolSetting watermark = registerSetting(new BoolSetting("watermark", "Watermark", true));

    private final NumberSetting topBarX = registerSetting(new NumberSetting("topBarX", "TopBar X", 0.0, -400.0, 1200.0, 1.0));
    private final NumberSetting topBarY = registerSetting(new NumberSetting("topBarY", "TopBar Y", 0.0, -100.0, 800.0, 1.0));
    private final NumberSetting leftX = registerSetting(new NumberSetting("leftX", "Left Panel X", 6.0, -400.0, 1200.0, 1.0));
    private final NumberSetting leftY = registerSetting(new NumberSetting("leftY", "Left Panel Y", 24.0, -100.0, 800.0, 1.0));
    private final NumberSetting targetX = registerSetting(new NumberSetting("targetX", "Target HUD X", 0.0, -800.0, 800.0, 1.0));
    private final NumberSetting targetY = registerSetting(new NumberSetting("targetY", "Target HUD Y", 22.0, -600.0, 600.0, 1.0));
    private final NumberSetting listX = registerSetting(new NumberSetting("listX", "Module List X", -6.0, -800.0, 800.0, 1.0));
    private final NumberSetting listY = registerSetting(new NumberSetting("listY", "Module List Y", 22.0, -600.0, 600.0, 1.0));
    private final NumberSetting watermarkX = registerSetting(new NumberSetting("watermarkX", "Watermark X", 0.0, -800.0, 800.0, 1.0));
    private final NumberSetting watermarkY = registerSetting(new NumberSetting("watermarkY", "Watermark Y", -12.0, -600.0, 600.0, 1.0));

    private final Deque<Long> lmbClicks = new ArrayDeque<>();
    private final Deque<Long> rmbClicks = new ArrayDeque<>();
    private boolean lmbDown;
    private boolean rmbDown;
    private double lastX;
    private double lastZ;
    private float speedBps;

    public HudModule() {
        super("HUD", "Единый модуль для элементов HUD и их позиций", Category.HUD);
        setEnabled(true);
    }

    @Override
    public void onTick() {
        updateSpeed();
        updateCps();
    }

    private void updateSpeed() {
        var player = mc().player;
        if (player == null) {
            speedBps = 0.0f;
            return;
        }
        double dx = player.getX() - lastX;
        double dz = player.getZ() - lastZ;
        lastX = player.getX();
        lastZ = player.getZ();
        speedBps = (float) (Math.sqrt(dx * dx + dz * dz) * 20.0);
    }

    private void updateCps() {
        if (mc().getWindow() == null || mc().currentScreen != null) {
            return;
        }
        long now = System.currentTimeMillis();
        long handle = mc().getWindow().getHandle();
        boolean lmb = GLFW.glfwGetMouseButton(handle, GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
        boolean rmb = GLFW.glfwGetMouseButton(handle, GLFW.GLFW_MOUSE_BUTTON_RIGHT) == GLFW.GLFW_PRESS;

        if (lmb && !lmbDown) {
            lmbClicks.addLast(now);
        }
        if (rmb && !rmbDown) {
            rmbClicks.addLast(now);
        }
        lmbDown = lmb;
        rmbDown = rmb;
        trimClicks(now);
    }

    private void trimClicks(long now) {
        while (!lmbClicks.isEmpty() && now - lmbClicks.peekFirst() > 1000L) {
            lmbClicks.removeFirst();
        }
        while (!rmbClicks.isEmpty() && now - rmbClicks.peekFirst() > 1000L) {
            rmbClicks.removeFirst();
        }
    }

    public boolean showFps() { return fps.get(); }
    public boolean showPing() { return ping.get(); }
    public boolean showClock() { return clock.get(); }
    public boolean showHealth() { return health.get(); }
    public boolean showArmor() { return armor.get(); }
    public boolean showCoordinates() { return coordinates.get(); }
    public boolean showSpeedometer() { return speedometer.get(); }
    public boolean showDirection() { return direction.get(); }
    public boolean showCps() { return cps.get(); }
    public boolean showReach() { return reach.get(); }
    public boolean showCombo() { return combo.get(); }
    public boolean showTotem() { return totem.get(); }
    public boolean showGapple() { return gapple.get(); }
    public boolean showBiome() { return biome.get(); }
    public boolean showServerInfo() { return serverInfo.get(); }
    public boolean showPotions() { return potions.get(); }
    public boolean showTargetHud() { return targetHud.get(); }
    public boolean showModuleList() { return moduleList.get(); }
    public boolean showWatermark() { return watermark.get(); }

    public int topBarX() { return topBarX.get().intValue(); }
    public int topBarY() { return topBarY.get().intValue(); }
    public int leftX() { return leftX.get().intValue(); }
    public int leftY() { return leftY.get().intValue(); }
    public int targetXOffset() { return targetX.get().intValue(); }
    public int targetYOffset() { return targetY.get().intValue(); }
    public int moduleListXOffset() { return listX.get().intValue(); }
    public int moduleListYOffset() { return listY.get().intValue(); }
    public int watermarkXOffset() { return watermarkX.get().intValue(); }
    public int watermarkYOffset() { return watermarkY.get().intValue(); }

    public void setLeftPosition(int x, int y) {
        leftX.load((double) x);
        leftY.load((double) y);
    }

    public void setTopBarPosition(int x, int y) {
        topBarX.load((double) x);
        topBarY.load((double) y);
    }

    public void setTargetOffset(int x, int y) {
        targetX.load((double) x);
        targetY.load((double) y);
    }

    public void setModuleListOffset(int x, int y) {
        listX.load((double) x);
        listY.load((double) y);
    }

    public void setWatermarkOffset(int x, int y) {
        watermarkX.load((double) x);
        watermarkY.load((double) y);
    }

    public float getSpeedBps() {
        return speedBps;
    }

    public int getLeftCps() {
        trimClicks(System.currentTimeMillis());
        return lmbClicks.size();
    }

    public int getRightCps() {
        trimClicks(System.currentTimeMillis());
        return rmbClicks.size();
    }
    public int getXOffset() {
    return 5; // Дефолтный отступ по иксу, майнкрафт его сожрёт
}

public int getYOffset() {
    return 5; // Дефолтный отступ по игреку
}
}
