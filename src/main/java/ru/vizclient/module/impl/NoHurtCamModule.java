package ru.vizclient.module.impl;

import ru.vizclient.module.Category;
import ru.vizclient.module.Module;

public class NoHurtCamModule extends Module {
    public NoHurtCamModule() {
        super("No Hurt Cam", "Убирает тряску камеры при уроне", Category.RENDER);
    }
}
