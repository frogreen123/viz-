package ru.vizclient.module.impl;

import ru.vizclient.module.Category;
import ru.vizclient.module.Module;
import ru.vizclient.module.setting.ModeSetting;
import ru.vizclient.module.setting.NumberSetting;

import java.util.List;

public class AspectRatioModule extends Module {
    private final ModeSetting mode = registerSetting(new ModeSetting(
            "mode",
            "Aspect Mode",
            "Off",
            List.of("Off", "4:3", "5:4", "16:9", "21:9", "Custom")
    ));
    private final NumberSetting customW = registerSetting(new NumberSetting("customW", "Custom W", 16.0, 4.0, 32.0, 1.0));
    private final NumberSetting customH = registerSetting(new NumberSetting("customH", "Custom H", 9.0, 4.0, 32.0, 1.0));

    public AspectRatioModule() {
        super("Aspect Ratio", "Меняет aspect ratio через матрицу проекции", Category.RENDER);
    }

    public float getAspect() {
        String m = mode.get();
        return switch (m) {
            case "4:3" -> 4.0f / 3.0f;
            case "5:4" -> 5.0f / 4.0f;
            case "16:9" -> 16.0f / 9.0f;
            case "21:9" -> 21.0f / 9.0f;
            case "Custom" -> customW.get().floatValue() / customH.get().floatValue();
            default -> 0.0f;
        };
    }
}

