package ru.vizclient.module.impl;

import ru.vizclient.module.Category;
import ru.vizclient.module.Module;

public class HealthModule extends Module {
    public HealthModule() {
        super("Health", "Здоровье и абсорбция", Category.HUD);
        setEnabled(true);
    }
}

