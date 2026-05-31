package ru.vizclient.module.impl;

import ru.vizclient.module.Category;
import ru.vizclient.module.Module;

public class ModuleListModule extends Module {
    public ModuleListModule() {
        super("Module List", "Список активных модулей справа", Category.HUD);
        setEnabled(true);
    }
}
