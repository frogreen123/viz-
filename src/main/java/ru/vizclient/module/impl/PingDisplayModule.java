package ru.vizclient.module.impl;

import ru.vizclient.module.Category;
import ru.vizclient.module.Module;

public class PingDisplayModule extends Module {
    public PingDisplayModule() {
        super("Ping", "Показывает текущий пинг", Category.HUD);
        setEnabled(true);
    }
}
