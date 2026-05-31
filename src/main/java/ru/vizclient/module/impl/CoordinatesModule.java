package ru.vizclient.module.impl;

import ru.vizclient.module.Category;
import ru.vizclient.module.Module;

public class CoordinatesModule extends Module {
    public CoordinatesModule() {
        super("Coordinates", "Показывает координаты X Y Z", Category.HUD);
        setEnabled(true);
    }
}
