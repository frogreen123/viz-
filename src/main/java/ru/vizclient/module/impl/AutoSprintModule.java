package ru.vizclient.module.impl;

import ru.vizclient.module.Category;
import ru.vizclient.module.Module;
import ru.vizclient.module.setting.BoolSetting;

public class AutoSprintModule extends Module {
    private final BoolSetting omni = registerSetting(new BoolSetting("omni", "Omni Sprint", false));

    public AutoSprintModule() {
        super("Auto Sprint", "Автоматически включает спринт", Category.MOVEMENT);
    }

    @Override
    public void onTick() {
        if (mc().player == null || mc().currentScreen != null) {
            return;
        }
        boolean moving = omni.get() ? mc().player.input.movementForward != 0 || mc().player.input.movementSideways != 0 : mc().player.input.movementForward > 0;
        if (moving && !mc().player.isSneaking() && !mc().player.isTouchingWater()) {
            mc().player.setSprinting(true);
        }
    }
}
