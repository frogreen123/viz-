package ru.vizclient.module.impl;

import ru.vizclient.module.Category;
import ru.vizclient.module.Module;

public class FpsDisplayModule extends Module {
    public FpsDisplayModule() {
        super("FPS", "Показывает текущий FPS", Category.HUD);
        setEnabled(true);
    }
}
