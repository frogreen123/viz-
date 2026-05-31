package ru.vizclient.render;

import net.minecraft.client.gui.DrawContext;

/**
 * Утилиты рендера: скруглённые прямоугольники, цвета, lerp.
 */
public final class RenderUtil {

    private RenderUtil() {}

    // ── Цветовая палитра (тёмно-синий / фиолетовый) ──────────────────────
    public static final int C_BG        = 0xE8070B18;  // фон панели
    public static final int C_BG2       = 0xEA0C1024;  // фон модуля
    public static final int C_BG_HOVER  = 0xFF141830;  // наведение
    public static final int C_BG_ON     = 0xFF110D28;  // включён
    public static final int C_ACCENT    = 0xFF7C5FD5;  // фиолетовый
    public static final int C_ACCENT2   = 0xFF5A3FAD;  // тёмный фиолетовый
    public static final int C_ACCENT_L  = 0xFFAA88FF;  // светло-фиолетовый
    public static final int C_HEADER    = 0xFF0D1030;  // заголовок
    public static final int C_SEP       = 0xFF1E1840;  // разделитель
    public static final int C_TEXT      = 0xFFFFFFFF;
    public static final int C_TEXT_DIM  = 0xFF9988CC;
    public static final int C_TEXT_OFF  = 0xFF554477;
    public static final int C_HEALTH    = 0xFFDD4444;
    public static final int C_ARMOR     = 0xFF4488DD;
    public static final int C_GREEN     = 0xFF44DD88;

    // ── Скруглённый прямоугольник (радиус через пиксели) ─────────────────

    /**
     * Рисует прямоугольник со скруглёнными углами.
     * @param r  радиус скругления (1–6 рекомендуется)
     */
    public static void roundedRect(DrawContext ctx, int x, int y, int w, int h, int r, int color) {
        if (r <= 0 || w <= 0 || h <= 0) { ctx.fill(x, y, x + w, y + h, color); return; }
        r = Math.min(r, Math.min(w / 2, h / 2));

        // Центр + горизонтальные и вертикальные полосы
        ctx.fill(x + r, y,         x + w - r, y + h,     color); // вертикальная полоса
        ctx.fill(x,     y + r,     x + r,     y + h - r, color); // левая
        ctx.fill(x + w - r, y + r, x + w,     y + h - r, color); // правая

        // Углы через аппроксимацию окружности
        for (int i = 0; i < r; i++) {
            int len = (int) Math.sqrt((double) r * r - (double) (r - i - 1) * (r - i - 1));
            // Верх
            ctx.fill(x + r - len,         y + i,         x + r,             y + i + 1, color);
            ctx.fill(x + w - r,           y + i,         x + w - r + len,   y + i + 1, color);
            // Низ
            ctx.fill(x + r - len,         y + h - i - 1, x + r,             y + h - i, color);
            ctx.fill(x + w - r,           y + h - i - 1, x + w - r + len,   y + h - i, color);
        }
    }

    /**
     * Скруглённый прямоугольник только сверху (для заголовков).
     */
    public static void roundedRectTop(DrawContext ctx, int x, int y, int w, int h, int r, int color) {
        if (r <= 0) { ctx.fill(x, y, x + w, y + h, color); return; }
        r = Math.min(r, Math.min(w / 2, h / 2));

        ctx.fill(x + r, y,         x + w - r, y + h, color);
        ctx.fill(x,     y + r,     x + r,     y + h, color);
        ctx.fill(x + w - r, y + r, x + w,     y + h, color);

        for (int i = 0; i < r; i++) {
            int len = (int) Math.sqrt((double) r * r - (double) (r - i - 1) * (r - i - 1));
            ctx.fill(x + r - len,       y + i, x + r,           y + i + 1, color);
            ctx.fill(x + w - r,         y + i, x + w - r + len, y + i + 1, color);
        }
    }

    /**
     * Скруглённый прямоугольник только снизу (для последних элементов).
     */
    public static void roundedRectBottom(DrawContext ctx, int x, int y, int w, int h, int r, int color) {
        if (r <= 0) { ctx.fill(x, y, x + w, y + h, color); return; }
        r = Math.min(r, Math.min(w / 2, h / 2));

        ctx.fill(x + r, y,         x + w - r, y + h, color);
        ctx.fill(x,     y,         x + r,     y + h - r, color);
        ctx.fill(x + w - r, y,     x + w,     y + h - r, color);

        for (int i = 0; i < r; i++) {
            int len = (int) Math.sqrt((double) r * r - (double) (r - i - 1) * (r - i - 1));
            ctx.fill(x + r - len,       y + h - i - 1, x + r,           y + h - i, color);
            ctx.fill(x + w - r,         y + h - i - 1, x + w - r + len, y + h - i, color);
        }
    }

    /**
     * Горизонтальный градиент (лево → право).
     */
    public static void gradientH(DrawContext ctx, int x, int y, int w, int h, int colorL, int colorR) {
        ctx.fillGradient(x, y, x + w, y + h, colorL, colorR);
    }

    // ── Прогресс-бар ─────────────────────────────────────────────────────

    public static void progressBar(DrawContext ctx, int x, int y, int w, int h, float pct, int fill, int bg, int r) {
        roundedRect(ctx, x, y, w, h, r, bg);
        int fw = Math.max(r * 2, (int) (w * Math.min(1f, Math.max(0f, pct))));
        if (fw > 0) roundedRect(ctx, x, y, fw, h, r, fill);
        // блик
        ctx.fill(x + r, y, x + fw - r, y + 1, 0x30FFFFFF);
    }

    // ── Линейная интерполяция (для анимаций) ──────────────────────────────

    public static float lerp(float a, float b, float t) {
        return a + (b - a) * clamp(t, 0f, 1f);
    }

    public static float clamp(float v, float min, float max) {
        return Math.max(min, Math.min(max, v));
    }

    /** Скорость анимации (чем больше, тем быстрее). */
    public static float animStep(float current, float target, float speed, float delta) {
        float diff = target - current;
        if (Math.abs(diff) < 0.001f) return target;
        return current + diff * Math.min(1f, speed * delta);
    }

    // ── Цвет здоровья (зелёный → жёлтый → красный) ──────────────────────

    public static int healthColor(float pct) {
        pct = clamp(pct, 0f, 1f);
        if (pct > 0.5f) {
            float t = (pct - 0.5f) * 2f;
            return argb(255, (int)(255 * (1f - t)), 200, 50);
        } else {
            float t = pct * 2f;
            return argb(255, 220, (int)(50 * t), 50);
        }
    }

    public static int argb(int a, int r, int g, int b) {
        return ((a & 0xFF) << 24) | ((r & 0xFF) << 16) | ((g & 0xFF) << 8) | (b & 0xFF);
    }

    /** Смешивает два цвета с коэффициентом t [0..1]. */
    public static int blendColor(int c1, int c2, float t) {
        int a1 = (c1 >> 24) & 0xFF, r1 = (c1 >> 16) & 0xFF, g1 = (c1 >> 8) & 0xFF, b1 = c1 & 0xFF;
        int a2 = (c2 >> 24) & 0xFF, r2 = (c2 >> 16) & 0xFF, g2 = (c2 >> 8) & 0xFF, b2 = c2 & 0xFF;
        return argb(
            (int)(a1 + (a2 - a1) * t),
            (int)(r1 + (r2 - r1) * t),
            (int)(g1 + (g2 - g1) * t),
            (int)(b1 + (b2 - b1) * t)
        );
    }
}