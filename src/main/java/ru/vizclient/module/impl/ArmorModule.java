package ru.vizclient.module.impl;

import ru.vizclient.module.Category;
import ru.vizclient.module.Module;

public class ArmorModule extends Module {
    public ArmorModule() {
        super("Armor", "Броня и прочность (в HUD)", Category.HUD);
        setEnabled(true);
    }
}

