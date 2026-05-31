package ru.vizclient.module.impl;

import ru.vizclient.module.Category;
import ru.vizclient.module.Module;
import ru.vizclient.module.setting.BoolSetting;
import ru.vizclient.module.setting.ModeSetting;
import ru.vizclient.module.setting.NumberSetting;

import java.util.List;

public class ViewModelModule extends Module {
    private final BoolSetting mainEnabled = registerSetting(new BoolSetting("mainEnabled", "Main Arm Enabled", true));
    private final BoolSetting offEnabled = registerSetting(new BoolSetting("offEnabled", "Offhand Arm Enabled", true));

    // Main arm (player main hand side)
    private final NumberSetting mainOffsetX = registerSetting(new NumberSetting("mainOffsetX", "Main Offset X", 0.0, -1.2, 1.2, 0.05));
    private final NumberSetting mainOffsetY = registerSetting(new NumberSetting("mainOffsetY", "Main Offset Y", 0.0, -1.2, 1.2, 0.05));
    private final NumberSetting mainOffsetZ = registerSetting(new NumberSetting("mainOffsetZ", "Main Offset Z", 0.0, -1.2, 1.2, 0.05));
    private final NumberSetting mainScale = registerSetting(new NumberSetting("mainScale", "Main Scale", 1.0, 0.4, 1.8, 0.05));
    private final NumberSetting mainSwingPower = registerSetting(new NumberSetting("mainSwingPower", "Main Swing Power", 0.25, 0.0, 1.5, 0.05));
    private final NumberSetting mainSwingSpeed = registerSetting(new NumberSetting("mainSwingSpeed", "Main Swing Speed", 1.0, 0.4, 2.4, 0.05));
    private final ModeSetting mainSwingStyle = registerSetting(new ModeSetting(
            "mainSwingStyle",
            "Main Swing Style",
            "Smooth",
            List.of("Smooth", "Pop", "Slide")
    ));

    // Off arm (other side)
    private final NumberSetting offOffsetX = registerSetting(new NumberSetting("offOffsetX", "Off Offset X", 0.0, -1.2, 1.2, 0.05));
    private final NumberSetting offOffsetY = registerSetting(new NumberSetting("offOffsetY", "Off Offset Y", 0.0, -1.2, 1.2, 0.05));
    private final NumberSetting offOffsetZ = registerSetting(new NumberSetting("offOffsetZ", "Off Offset Z", 0.0, -1.2, 1.2, 0.05));
    private final NumberSetting offScale = registerSetting(new NumberSetting("offScale", "Off Scale", 1.0, 0.4, 1.8, 0.05));
    private final NumberSetting offSwingPower = registerSetting(new NumberSetting("offSwingPower", "Off Swing Power", 0.25, 0.0, 1.5, 0.05));
    private final NumberSetting offSwingSpeed = registerSetting(new NumberSetting("offSwingSpeed", "Off Swing Speed", 1.0, 0.4, 2.4, 0.05));
    private final ModeSetting offSwingStyle = registerSetting(new ModeSetting(
            "offSwingStyle",
            "Off Swing Style",
            "Smooth",
            List.of("Smooth", "Pop", "Slide")
    ));

    public ViewModelModule() {
        super("View Model", "Настройка рук (2 руки) и анимации свинга", Category.RENDER);
    }

    public boolean isMainEnabled() {
        return mainEnabled.get();
    }

    public boolean isOffEnabled() {
        return offEnabled.get();
    }

    public float getMainOffsetX() {
        return mainOffsetX.get().floatValue();
    }

    public float getMainOffsetY() {
        return mainOffsetY.get().floatValue();
    }

    public float getMainOffsetZ() {
        return mainOffsetZ.get().floatValue();
    }

    public float getMainScale() {
        return mainScale.get().floatValue();
    }

    public float getMainSwingPower() {
        return mainSwingPower.get().floatValue();
    }

    public float getMainSwingSpeed() {
        return mainSwingSpeed.get().floatValue();
    }

    public String getMainSwingStyle() {
        return mainSwingStyle.get();
    }

    public float getOffOffsetX() {
        return offOffsetX.get().floatValue();
    }

    public float getOffOffsetY() {
        return offOffsetY.get().floatValue();
    }

    public float getOffOffsetZ() {
        return offOffsetZ.get().floatValue();
    }

    public float getOffScale() {
        return offScale.get().floatValue();
    }

    public float getOffSwingPower() {
        return offSwingPower.get().floatValue();
    }

    public float getOffSwingSpeed() {
        return offSwingSpeed.get().floatValue();
    }

    public String getOffSwingStyle() {
        return offSwingStyle.get();
    }
}
