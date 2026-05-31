package ru.vizclient.module.impl;

import ru.vizclient.module.Category;
import ru.vizclient.module.Module;

public class PotionStatusModule extends Module {
    public PotionStatusModule() {
        super("Potions", "Активные эффекты в HUD", Category.HUD);
        setEnabled(true);
    }
}

