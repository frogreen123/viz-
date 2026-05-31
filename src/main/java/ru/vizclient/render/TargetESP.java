package ru.vizclient.render;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.LivingEntity;
import ru.vizclient.module.Category;
import ru.vizclient.module.Module;

public class TargetESP extends Module {
    private static final MinecraftClient mc = MinecraftClient.getInstance();

    public TargetESP() {
        super("TargetESP", "Подсвечивает текущую цель", Category.RENDER);
    }

    public static void render2D(DrawContext context) {
        if (mc.targetedEntity instanceof LivingEntity target && target.isAlive()) {
            int screenW = mc.getWindow().getScaledWidth();
            int screenH = mc.getWindow().getScaledHeight();

            int boxW = 50;
            int boxH = 70;
            int x = (screenW / 2) - (boxW / 2);
            int y = (screenH / 2) - (boxH / 2) + 20;

            int color = 0xFFDD00FF; // Фиолетово-розовый неон
            int len = 12;

            // Левый верхний угол
            context.fill(x, y, x + len, y + 2, color);
            context.fill(x, y, x + 2, y + len, color);

            // Правый верхний угол
            context.fill(x + boxW - len, y, x + boxW, y + 2, color);
            context.fill(x + boxW - 2, y, x + boxW, y + len, color);

            // Левый нижний угол
            context.fill(x, y + boxH - 2, x + len, y + boxH, color);
            context.fill(x, y + boxH - len, x + 2, y + boxH, color);

            // Правый нижний угол
            context.fill(x + boxW - len, y + boxH - 2, x + boxW, y + boxH, color);
            context.fill(x + boxW - 2, y + boxH - len, x + boxW, y + boxH, color);

            String hpStr = String.format("HP: %.1f", target.getHealth());
            context.drawTextWithShadow(mc.textRenderer, "§c" + hpStr, x + (boxW / 2) - (mc.textRenderer.getWidth(hpStr) / 2), y + boxH + 4, -1);
        }
    }
}