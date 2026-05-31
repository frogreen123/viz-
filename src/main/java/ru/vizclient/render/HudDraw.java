package ru.vizclient.render;

import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;

public final class HudDraw {
    public static final int ACCENT = 0xFF9D6CFF;
    public static final int ACCENT_DARK = 0xFF6C3A9D;
    public static final int BG = 0xE0080C14;
    public static final int BG_SOFT = 0xB00A0E16;

    private HudDraw() {
    }

    public static int drawCard(DrawContext ctx, TextRenderer tr, String title, String value, int x, int y, int accent) {
        String line = title + " §f" + value;
        int w = tr.getWidth(line);
        int pad = 6;
        ctx.fill(x, y, x + w + pad * 2 + 3, y + 12, BG);
        ctx.fill(x, y, x + 2, y + 12, accent);
        ctx.drawTextWithShadow(tr, line, x + pad + 1, y + 2, 0xFFFFFFFF);
        return y + 13;
    }

    public static void drawPanel(DrawContext ctx, int x, int y, int w, int h) {
        ctx.fill(x, y, x + w, y + h, BG);
        ctx.fill(x, y, x + w, y + 1, ACCENT);
        ctx.fill(x, y + h - 1, x + w, y + h, ACCENT_DARK);
        ctx.fill(x, y, x + 2, y + h, ACCENT);
    }

    public static void drawBar(DrawContext ctx, int x, int y, int w, int h, float percent, int fillColor, int bgColor) {
        ctx.fill(x, y, x + w, y + h, bgColor);
        int fillW = Math.max(1, (int) (w * Math.min(1.0f, Math.max(0.0f, percent))));
        ctx.fill(x, y, x + fillW, y + h, fillColor);
    }

    public static int color(int r, int g, int b, int a) {
        return (a & 0xFF) << 24 | (r & 0xFF) << 16 | (g & 0xFF) << 8 | (b & 0xFF);
    }
}
