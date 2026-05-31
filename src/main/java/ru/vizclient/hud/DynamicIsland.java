package ru.vizclient.hud;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import ru.vizclient.render.RenderUtil;

import java.text.SimpleDateFormat;
import java.util.Date;

public class DynamicIsland {
    private static final MinecraftClient mc = MinecraftClient.getInstance();
    private static final SimpleDateFormat TIME_FMT = new SimpleDateFormat("HH:mm");

    private static String notification = "";
    private static long notificationEnd = 0;

    public static void notify(String message, int durationMs) {
        notification = message;
        notificationEnd = System.currentTimeMillis() + durationMs;
    }

    public static void draw(DrawContext context) {
        if (mc.options.hudHidden || mc.player == null) return;

        int screenW = mc.getWindow().getScaledWidth();
        int width = 200;
        int height = 24;
        int x = (screenW / 2) - (width / 2);
        int y = 6;

        boolean hasNotif = System.currentTimeMillis() < notificationEnd;
        String displayText = hasNotif ? notification
                : "FALSE VISUALS  §8|  §7" + mc.getCurrentFps() + " FPS";

        int textW = mc.textRenderer.getWidth(displayText.replaceAll("§.", ""));
        width = Math.max(200, textW + 40);
        x = (screenW / 2) - (width / 2);

        RenderUtil.roundedRect(context, x, y, width, height, 8, 0xEE0D0D14);
        RenderUtil.gradientH(context, x + 12, y, width - 24, 1, 0xFFDD00FF, 0xFF6600FF);

        if (hasNotif) {
            context.drawTextWithShadow(mc.textRenderer, "§d" + displayText, x + 14, y + 8, 0xFFFFFFFF);
        } else {
            context.drawTextWithShadow(mc.textRenderer, "§d" + displayText, x + 14, y + 4, 0xFFFFFFFF);
            String ping = "PING: " + (mc.getNetworkHandler() != null && mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid()) != null
                    ? mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid()).getLatency() : 0);
            context.drawTextWithShadow(mc.textRenderer, "§7" + ping + "  §5" + TIME_FMT.format(new Date()), x + 14, y + 14, 0xFFBBBBBB);
        }
    }
}
