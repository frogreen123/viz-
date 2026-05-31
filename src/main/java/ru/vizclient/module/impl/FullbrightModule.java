package ru.vizclient.module.impl;

import ru.vizclient.module.Category;
import ru.vizclient.module.Module;

public class FullbrightModule extends Module {
    private double savedGamma = 1.0;

    public FullbrightModule() {
        super("FullBright", "Максимальная яркость (легит gamma)", Category.RENDER);
    }

    @Override
    public void onEnable() {
        var gamma = mc().options.getGamma();
        savedGamma = gamma.getValue();
        gamma.setValue(16.0);
    }

    @Override
    public void onDisable() {
        mc().options.getGamma().setValue(savedGamma);
    }
}
