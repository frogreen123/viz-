package ru.vizclient.render;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.util.math.Direction;
import ru.vizclient.module.Module;
import ru.vizclient.module.ModuleManager;
import ru.vizclient.module.impl.HudModule;

import java.text.SimpleDateFormat;
import java.util.Comparator;
import java.util.Date;
import java.util.List;

public final class HudOverlay {

    private static final SimpleDateFormat TIME_FMT = new SimpleDateFormat("HH:mm");

    // Анимации для модуль-листа (плавное появление)
    private static float moduleListAnim = 0f;
    private static long lastTime = System.currentTimeMillis();

    private HudOverlay() {}

    public static void render(DrawContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null) return;

        HudModule hud = (HudModule) ModuleManager.get("HUD");
        if (hud == null || !hud.isEnabled()) return;

        long now   = System.currentTimeMillis();
        float dt   = Math.min((now - lastTime) / 1000f, 0.1f);
        lastTime   = now;

        var tr  = mc.textRenderer;
        int sw  = mc.getWindow().getScaledWidth();
        int sh  = mc.getWindow().getScaledHeight();

        // ── WATERMARK ────────────────────────────────────────────────────
        if (hud.showWatermark()) {
            renderWatermark(ctx, mc, hud);
        }

        // ── TOP BAR ──────────────────────────────────────────────────────
        renderTopBar(ctx, mc, hud, sw);

        // ── LEFT PANEL (здоровье, броня, направление) ────────────────────
        renderLeftPanel(ctx, mc, hud);

        // ── MODULE LIST ──────────────────────────────────────────────────
        if (hud.showModuleList()) {
            moduleListAnim = RenderUtil.animStep(moduleListAnim, 1f, 6f, dt);
            renderModuleList(ctx, mc, hud, sw, moduleListAnim);
        }

        // ── TARGET HUD ───────────────────────────────────────────────────
        if (hud.showTargetHud() && mc.targetedEntity instanceof net.minecraft.entity.LivingEntity target) {
            renderTargetHud(ctx, mc, hud, target, sw, sh);
        }

        // ── POTIONS ──────────────────────────────────────────────────────
        if (hud.showPotions()) {
            renderPotions(ctx, mc, sw);
        }
    }

    // ─────────────────────────────────────────────────────────────────────
    private static void renderWatermark(DrawContext ctx, MinecraftClient mc, HudModule hud) {
        var tr = mc.textRenderer;
        int wx = 5 + hud.watermarkXOffset();
        int wy = 5 + hud.watermarkYOffset();

        String name = "VizVisuals";
        String ver  = "1.21.1";
        int w = tr.getWidth(name) + 18;
        int h = 22;

        RenderUtil.roundedRect(ctx, wx, wy, w, h, 5, RenderUtil.C_BG);
        // Фиолетовая полоска слева
        RenderUtil.roundedRect(ctx, wx, wy, 3, h, 2, RenderUtil.C_ACCENT);

        // "Viz" белый + "Visuals" светло-фиолетовый
        ctx.drawTextWithShadow(tr, "§fViz§dVisuals", wx + 8, wy + 3,  0xFFFFFFFF);
        ctx.drawTextWithShadow(tr, "§8" + ver,        wx + 8, wy + 13, 0xFFAAAAAA);
    }

    // ─────────────────────────────────────────────────────────────────────
    private static void renderTopBar(DrawContext ctx, MinecraftClient mc, HudModule hud, int sw) {
        var tr = mc.textRenderer;

        record Item(String label, String value) {}
        java.util.List<Item> items = new java.util.ArrayList<>();

        if (hud.showFps())   items.add(new Item("FPS",    String.valueOf(mc.getCurrentFps())));
        if (hud.showPing())  {
            int ping = getPing(mc);
            String pc = ping < 80 ? "§a" : ping < 150 ? "§e" : "§c";
            items.add(new Item("PING", pc + ping + "§8ms"));
        }
        if (hud.showClock()) items.add(new Item("TIME", TIME_FMT.format(new Date())));
        if (hud.showServerInfo()) {
            var entry = mc.getCurrentServerEntry();
            items.add(new Item("SERVER", entry != null ? entry.address : "Singleplayer"));
        }

        if (items.isEmpty()) return;

        int padH  = 10;
        int h     = 18;
        int sep   = 1;
        int bx    = hud.topBarX();
        int by    = hud.topBarY();

        // Считаем суммарную ширину
        int totalW = items.stream().mapToInt(it -> tr.getWidth("§8" + it.label() + " §f" + it.value()) + padH * 2).sum()
                   + sep * (items.size() - 1);
        int startX = (bx == 0) ? (sw - totalW) / 2 : bx;

        // Фон всей полосы
        RenderUtil.roundedRect(ctx, startX, by, totalW, h, 5, RenderUtil.C_BG);
        // Верхняя акцентная линия
        ctx.fill(startX + 5, by, startX + totalW - 5, by + 1, RenderUtil.C_ACCENT);

        int x = startX;
        for (int i = 0; i < items.size(); i++) {
            var it  = items.get(i);
            String line = "§8" + it.label() + " §f" + it.value();
            int w = tr.getWidth(line) + padH * 2;

            if (i > 0) ctx.fill(x, by + 3, x + sep, by + h - 3, RenderUtil.C_SEP);

            ctx.drawTextWithShadow(tr, line, x + padH, by + 5, 0xFFFFFFFF);
            x += w + sep;
        }
    }

    // ─────────────────────────────────────────────────────────────────────
    private static void renderLeftPanel(DrawContext ctx, MinecraftClient mc, HudModule hud) {
        if (mc.player == null) return;
        var player = mc.player;
        var tr     = mc.textRenderer;
        int x      = hud.leftX();
        int y      = hud.leftY();

        // ── Здоровье ─────────────────────────────────────────────────────
        if (hud.showHealth()) {
            float hp    = player.getHealth();
            float maxHp = player.getMaxHealth();
            float pct   = hp / maxHp;

            RenderUtil.roundedRect(ctx, x, y, 100, 22, 5, RenderUtil.C_BG);
            ctx.drawTextWithShadow(tr,
                "§c❤ §f" + String.format("%.1f", hp) + "§8/§7" + (int) maxHp,
                x + 6, y + 3, 0xFFFFFFFF);
            RenderUtil.progressBar(ctx, x + 5, y + 15, 90, 4, pct,
                RenderUtil.healthColor(pct), 0xFF0A0E1E, 2);
            y += 24;
        }

        // ── Броня ─────────────────────────────────────────────────────────
        if (hud.showArmor()) {
            int armorVal = player.getArmor();
            float pct    = armorVal / 20f;

            RenderUtil.roundedRect(ctx, x, y, 100, 22, 5, RenderUtil.C_BG);
            ctx.drawTextWithShadow(tr,
                "§9🛡 §f" + armorVal + "§8/§720",
                x + 6, y + 3, 0xFFFFFFFF);
            RenderUtil.progressBar(ctx, x + 5, y + 15, 90, 4, pct,
                RenderUtil.C_ARMOR, 0xFF0A0E1E, 2);
            y += 24;
        }

        // ── Направление ───────────────────────────────────────────────────
        if (hud.showDirection()) {
            Direction dir = player.getHorizontalFacing();
            String dirStr = switch (dir) {
                case NORTH -> "§bN §8(Z-)";
                case SOUTH -> "§bS §8(Z+)";
                case EAST  -> "§bE §8(X+)";
                case WEST  -> "§bW §8(X-)";
                default    -> dir.name();
            };
            RenderUtil.roundedRect(ctx, x, y, 80, 14, 4, RenderUtil.C_BG);
            ctx.drawTextWithShadow(tr, "§8DIR §f" + dirStr.strip(), x + 5, y + 3, 0xFFFFFFFF);
            y += 16;
        }
    }

    // ─────────────────────────────────────────────────────────────────────
    private static void renderModuleList(DrawContext ctx, MinecraftClient mc,
                                         HudModule hud, int sw, float anim) {
        var tr = mc.textRenderer;
        List<Module> enabled = ModuleManager.enabled()
            .stream()
            .filter(m -> !(m instanceof HudModule))
            .sorted(Comparator.comparingInt(m -> -tr.getWidth(m.getName())))
            .toList();
        if (enabled.isEmpty()) return;

        int xOff = hud.getXOffset();
        int yOff = hud.getYOffset();
        int lineH = 14;
        int r     = 4;

        for (int i = 0; i < enabled.size(); i++) {
            String name = enabled.get(i).getName();
            int    w    = tr.getWidth(name) + 12;
            int    rx   = sw + xOff - (int)(w * anim);
            int    ry   = yOff + i * (lineH + 1);

            // Фон с плавным появлением (alpha зависит от anim)
            int alpha = (int)(anim * 0xE8);
            int bg    = (alpha << 24) | (RenderUtil.C_BG & 0x00FFFFFF);
            int ac    = (alpha << 24) | (RenderUtil.C_ACCENT & 0x00FFFFFF);

            RenderUtil.roundedRect(ctx, rx, ry, w, lineH, r, bg);
            // Правая акцентная полоска
            ctx.fill(rx + w - 2, ry + r, rx + w, ry + lineH - r, ac);

            ctx.drawTextWithShadow(tr, name, rx + 4, ry + 3, RenderUtil.C_ACCENT_L);
        }
    }

    // ─────────────────────────────────────────────────────────────────────
    private static void renderTargetHud(DrawContext ctx, MinecraftClient mc,
                                         HudModule hud,
                                         net.minecraft.entity.LivingEntity target,
                                         int sw, int sh) {
        var   tr    = mc.textRenderer;
        int   panW  = 170;
        int   panH  = 38;
        int   cx    = (sw - panW) / 2 + hud.targetXOffset();
        int   cy    = sh - 65 + hud.targetYOffset();

        float hp    = target.getHealth();
        float maxHp = target.getMaxHealth();
        float pct   = hp / maxHp;
        String name = target.getName().getString();

        RenderUtil.roundedRect(ctx, cx, cy, panW, panH, 5, RenderUtil.C_BG);
        // Верхняя полоска цвет здоровья
        ctx.fill(cx + 5, cy, cx + panW - 5, cy + 1, RenderUtil.healthColor(pct));

        ctx.drawTextWithShadow(tr, "§f" + name, cx + 8, cy + 5, 0xFFFFFFFF);
        ctx.drawTextWithShadow(tr,
            "§c" + String.format("%.1f", hp) + " §8/ §7" + (int) maxHp,
            cx + 8, cy + 16, 0xFFFFFFFF);

        RenderUtil.progressBar(ctx, cx + 6, cy + 29, panW - 12, 5, pct,
            RenderUtil.healthColor(pct), 0xFF0A0E1E, 2);
    }

    // ─────────────────────────────────────────────────────────────────────
    private static void renderPotions(DrawContext ctx, MinecraftClient mc, int sw) {
        if (mc.player == null) return;
        var tr      = mc.textRenderer;
        var effects = mc.player.getStatusEffects();
        if (effects.isEmpty()) return;

        int y = 50;
        for (StatusEffectInstance eff : effects) {
            String effName = eff.getEffectType().value().getName().getString();
            if (effName.length() > 14) effName = effName.substring(0, 12) + "..";
            int amp  = eff.getAmplifier() + 1;
            int secs = eff.getDuration() / 20;
            String timeStr = secs >= 60 ? (secs/60) + "m" + (secs%60) + "s" : secs + "s";
            String line = effName + (amp > 1 ? " " + amp : "") + " §8" + timeStr;
            int w = tr.getWidth(line) + 12;

            RenderUtil.roundedRect(ctx, sw - w - 2, y, w, 13, 4, RenderUtil.C_BG);
            ctx.fill(sw - 3, y + 4, sw - 1, y + 9, RenderUtil.C_ACCENT);
            ctx.drawTextWithShadow(tr, "§d" + line, sw - w + 2, y + 2, RenderUtil.C_TEXT_DIM);
            y += 15;
        }
    }

    // ── Утилиты ───────────────────────────────────────────────────────────
    private static int getPing(MinecraftClient mc) {
        try {
            if (mc.player == null || mc.getNetworkHandler() == null) return 0;
            PlayerListEntry e = mc.getNetworkHandler()
                .getPlayerListEntry(mc.player.getGameProfile().getId());
            return e != null ? e.getLatency() : 0;
        } catch (Exception ex) { return 0; }
    }
}
