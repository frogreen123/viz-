package ru.vizclient.module.impl;

import ru.vizclient.module.Category;
import ru.vizclient.module.Module;

public class ClockModule extends Module {
    public ClockModule() {
        super("Clock", "Локальное время на HUD", Category.HUD);
        setEnabled(true);
    }
}
