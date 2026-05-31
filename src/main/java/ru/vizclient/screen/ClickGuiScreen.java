package ru.vizclient.screen;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import ru.vizclient.core.ConfigManager;
import ru.vizclient.module.Category;
import ru.vizclient.module.Module;
import ru.vizclient.module.ModuleManager;
import ru.vizclient.module.setting.*;
import ru.vizclient.render.RenderUtil;

import java.util.*;

public class ClickGuiScreen extends Screen {

    private static final int PANEL_W = 134;
    private static final int HEADER_H = 24;
    private static final int MOD_H = 18;
    private static final int SET_H = 14;
    private static final Identifier WAIFU = Identifier.of("vizclient", "textures/gui/anime_girl.png");

    private final Map<Category, int[]> pos = new LinkedHashMap<>();
    private final Map<Category, Boolean> collapsed = new LinkedHashMap<>();
    private final Map<Category, Module> expanded = new LinkedHashMap<>();
    private final Map<Category, Integer> scroll = new LinkedHashMap<>();
    private Category dragCat = null;
    private int dragOffX, dragOffY;
    private long openTime;
    private float openAnim;
    private Category activeCategory = null;
    private String searchQuery = "";
    private boolean typing = false;
    private long blink;

    private boolean showProfilePicker = false;
    private List<String> profiles = new ArrayList<>();
    private String profileMsg = "";
    private long profileMsgEnd;

    public ClickGuiScreen() {
        super(Text.literal("ClickGUI"));
    }

    @Override
    protected void init() {
        openTime = System.currentTimeMillis();
        blink = System.currentTimeMillis();
        openAnim = 0f;
        int cols = Math.min(Category.values().length, 3);
        int startX = Math.max(10, (width - (cols * PANEL_W + (cols - 1) * 8)) / 2);
        int startY = Math.max(40, height / 3);
        int i = 0;
        for (Category cat : Category.values()) {
            if (!pos.containsKey(cat)) {
                int x = startX + (i % cols) * (PANEL_W + 8);
                int y = startY + (i / cols) * (220 + 8);
                pos.put(cat, new int[]{x, y});
                collapsed.putIfAbsent(cat, false);
                expanded.putIfAbsent(cat, null);
                scroll.putIfAbsent(cat, 0);
            }
            i++;
        }
        profiles = ConfigManager.listProfiles();
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        long now = System.currentTimeMillis();
        openAnim = Math.min(1f, (now - openTime) / 350f);
        float anim = easeOut(openAnim);
        blink = now;

        ctx.fillGradient(0, 0, width, height, 0xCC08040F, 0xCC140A22);

        int waifuSize = (int) (110 * anim);
        if (waifuSize > 0) {
            ctx.drawTexture(WAIFU, 10, height - waifuSize - 10, 0, 0, waifuSize, waifuSize, waifuSize, waifuSize);
        }

        int barH = 32;
        RenderUtil.roundedRect(ctx, 0, 0, width, barH, 0, 0xCC070B18);
        ctx.fill(0, barH - 1, width, barH, 0x447C5FD5);
        ctx.drawTextWithShadow(textRenderer, "§d§lVIZ  §7Nursultan Edition", 12, 9, 0xFFFFFFFF);
        String status = "§8" + ModuleManager.enabled().size() + "/" + ModuleManager.all().size() + " active";
        ctx.drawTextWithShadow(textRenderer, status, width - textRenderer.getWidth("X") - 12, 10, 0xFF776688);

        int sx = width / 2 - 80;
        int sy = 6;
        RenderUtil.roundedRect(ctx, sx, sy, 160, 20, 4, 0xAA0C1024);
        ctx.drawBorder(sx, sy, 160, 20, 0x447C5FD5);
        String searchDisplay = searchQuery.isEmpty() ? "§7Search..." : "§f" + searchQuery;
        if (typing && blink % 800 < 400) searchDisplay += "§f|";
        ctx.drawTextWithShadow(textRenderer, searchDisplay, sx + 5, sy + 6, 0xFF9988CC);

        int profileBtnX = width - 110;
        int profileBtnY = 4;
        int profileBtnW = 100;
        int profileBtnH = 24;
        boolean pHover = mx >= profileBtnX && mx <= profileBtnX + profileBtnW && my >= profileBtnY && my <= profileBtnY + profileBtnH;
        int pBg = pHover ? 0xCC1D1540 : 0xAA0C1024;
        RenderUtil.roundedRect(ctx, profileBtnX, profileBtnY, profileBtnW, profileBtnH, 4, pBg);
        ctx.drawBorder(profileBtnX, profileBtnY, profileBtnW, profileBtnH, 0x447C5FD5);
        ctx.drawTextWithShadow(textRenderer, "§7Config: §f" + ConfigManager.getCurrentProfile(), profileBtnX + 6, profileBtnY + 7, 0xFFFFFFFF);

        if (showProfilePicker) {
            int pickerX = profileBtnX;
            int pickerY = profileBtnY + profileBtnH + 2;
            int pickerW = profileBtnW + 60;
            int pickerH = Math.min(profiles.size() + 3, 8) * 16 + 8;
            RenderUtil.roundedRect(ctx, pickerX, pickerY, pickerW, pickerH, 4, 0xEE0C1024);
            ctx.drawBorder(pickerX, pickerY, pickerW, pickerH, 0x777C5FD5);

            int py = pickerY + 4;
            for (String p : profiles) {
                boolean cur = p.equals(ConfigManager.getCurrentProfile());
                boolean ph = mx >= pickerX + 2 && mx <= pickerX + pickerW - 2 && my >= py && my <= py + 14;
                if (ph || cur) ctx.fill(pickerX + 2, py, pickerX + pickerW - 2, py + 14, cur ? 0x441D1540 : 0x221D1540);
                ctx.drawTextWithShadow(textRenderer, (cur ? "§b• " : "§7  ") + p, pickerX + 8, py + 3, cur ? 0xFFAA88FF : 0xFF9988CC);
                py += 16;
            }
            ctx.drawTextWithShadow(textRenderer, "§a+ New", pickerX + 8, py + 3, 0xFF44DD88);
            py += 16;
            ctx.drawTextWithShadow(textRenderer, "§c× Delete current", pickerX + 8, py + 3, 0xFFDD4444);
        }

        int tabY = barH + 3;
        int tabX = 10;
        for (Category cat : Category.values()) {
            boolean hover = mx >= tabX && mx <= tabX + 14 && my >= tabY && my <= tabY + 14;
            boolean active = cat == activeCategory;
            ctx.fill(tabX + 2, tabY + 1, tabX + 12, tabY + 13, active ? 0xFF7C5FD5 : hover ? 0x887C5FD5 : 0x220C1024);
            if (active) ctx.fill(tabX, tabY, tabX + 2, tabY + 14, 0xFFAA88FF);
            tabX += 18;
        }

        boolean anyVisible = false;
        for (Category cat : Category.values()) {
            int[] p = pos.get(cat);
            if (p == null) continue;
            if (activeCategory != null && activeCategory != cat) continue;
            if (!searchQuery.isEmpty()) {
                boolean found = false;
                for (Module m : ModuleManager.byCategory(cat))
                    if (m.getName().toLowerCase().contains(searchQuery.toLowerCase())) { found = true; break; }
                if (!found) continue;
            }
            anyVisible = true;
            renderPanel(ctx, cat, p[0], p[1], mx, my, anim);
        }
        if (!anyVisible) {
            ctx.drawCenteredTextWithShadow(textRenderer, "§7No modules found", width / 2, height / 2, 0xFF776688);
        }

        if (profileMsg != null && System.currentTimeMillis() < profileMsgEnd) {
            ctx.drawCenteredTextWithShadow(textRenderer, "§d" + profileMsg, width / 2, height - 20, 0xFFCCCCCC);
        }

        super.render(ctx, mx, my, delta);
    }

    private void renderPanel(DrawContext ctx, Category cat, int px, int py, int mx, int my, float anim) {
        int panelH = calcPanelH(cat);
        int alpha = (int) (0xE8 * anim);
        int bg = (alpha << 24) | 0x070B18;
        int border = (int) (0x55 * anim) << 24 | 0x7C5FD5;

        RenderUtil.roundedRect(ctx, px, py, PANEL_W, panelH, 5, bg);
        ctx.fill(px, py, px + PANEL_W, py + 1, border);
        ctx.fill(px + 2, py + panelH - 1, px + PANEL_W - 2, py + panelH, 0x441E1840);
        RenderUtil.roundedRectTop(ctx, px + 1, py + 1, PANEL_W - 2, HEADER_H - 1, 4, 0xCC0D1030);

        ctx.drawTextWithShadow(textRenderer, cat.getDisplayName(), px + 7, py + 8, 0xFFAA88FF);
        String arrow = collapsed.getOrDefault(cat, false) ? "\u25BC" : "\u25B2";
        ctx.drawTextWithShadow(textRenderer, arrow, px + PANEL_W - 16, py + 8, 0xFF554477);

        if (collapsed.getOrDefault(cat, false)) return;

        List<Module> mods = ModuleManager.byCategory(cat);
        int scrollOff = scroll.getOrDefault(cat, 0);
        int maxVisible = Math.max(1, (panelH - HEADER_H) / MOD_H);
        int startIdx = Math.max(0, scrollOff);
        int endIdx = Math.min(mods.size(), startIdx + maxVisible + 2);
        int modY = py + HEADER_H + 2;

        for (int i = startIdx; i < endIdx; i++) {
            if (modY + MOD_H > py + panelH - 2) break;
            Module mod = mods.get(i);
            boolean hover = mx >= px + 2 && mx <= px + PANEL_W - 2 && my >= modY && my <= modY + MOD_H;
            boolean isOn = mod.isEnabled();
            boolean isExpanded = expanded.get(cat) == mod;

            int modBg;
            if (isExpanded) modBg = 0xCC181E3A;
            else if (hover) modBg = isOn ? 0xCC1D1540 : 0xCC141830;
            else modBg = isOn ? 0xCC110D28 : 0xCC0A0E1A;

            ctx.fill(px + 3, modY, px + PANEL_W - 3, modY + MOD_H, modBg);
            if (isOn) {
                ctx.fill(px + 4, modY + MOD_H - 1, px + PANEL_W - 4, modY + MOD_H, 0xAA7C5FD5);
            }
            int dotColor = isOn ? 0xFF7C5FD5 : 0xFF332244;
            ctx.fill(px + 7, modY + 7, px + 11, modY + 11, dotColor);
            ctx.drawTextWithShadow(textRenderer, mod.getName(), px + 16, modY + 5, isOn ? 0xFFDDCCFF : 0xFF776688);

            if (isExpanded) {
                int setY = modY + MOD_H;
                renderSettings(ctx, mod, px + 5, setY, PANEL_W - 10, mx, my);
                modY = setY + getSettingsHeight(mod) + 2;
            } else {
                modY += MOD_H;
            }
        }

        if (mods.size() > maxVisible) {
            float pct = (float) scrollOff / Math.max(1, mods.size() - maxVisible);
            int barH = Math.max(8, (maxVisible * MOD_H) / mods.size());
            int barY = py + HEADER_H + 1 + (int) ((modY - py - HEADER_H - 1 - barH) * pct);
            ctx.fill(px + PANEL_W - 2, barY, px + PANEL_W - 1, barY + barH, 0xFF7C5FD5);
        }
    }

    private void renderSettings(DrawContext ctx, Module mod, int sx, int sy, int sw, int mx, int my) {
        List<Setting<?>> settings = mod.getSettings();
        if (settings.isEmpty()) {
            ctx.drawTextWithShadow(textRenderer, "—", sx + 6, sy + 2, 0xFF554477);
            return;
        }
        int y = sy + 2;
        for (Setting<?> setting : settings) {
            if (y > sy + 200) break;
            boolean hover = mx >= sx && mx <= sx + sw && my >= y && my <= y + (setting instanceof NumberSetting ? 18 : SET_H);
            if (setting instanceof BoolSetting bool) {
                int dotCol = bool.get() ? 0xFF7C5FD5 : 0xFF332244;
                ctx.fill(sx + 2, y + 4, sx + 6, y + 8, dotCol);
                ctx.drawTextWithShadow(textRenderer, setting.getName(), sx + 11, y + 2, 0xFF9988CC);
                if (hover) ctx.fill(sx, y, sx + sw, y + SET_H, 0x22181E3A);
                y += SET_H + 1;
            } else if (setting instanceof NumberSetting num) {
                double val = num.get(), min = num.getMin(), max = num.getMax();
                float pct = (float) ((val - min) / (max - min));
                ctx.drawTextWithShadow(textRenderer, setting.getName(), sx + 2, y, 0xFF9988CC);
                ctx.drawTextWithShadow(textRenderer, String.format("%.1f", val), sx + sw - 28, y, 0xFFAA88FF);
                int barX = sx + 2, barY = y + 10, barW = sw - 4, barH = 3;
                RenderUtil.roundedRect(ctx, barX, barY, barW, barH, 2, 0xFF1A1430);
                int fillW = Math.max(4, (int) (barW * pct));
                RenderUtil.roundedRect(ctx, barX, barY, fillW, barH, 2, 0xFF7C5FD5);
                ctx.fill(barX + 1, barY, barX + fillW - 1, barY + 1, 0x40FFFFFF);
                if (hover) ctx.fill(sx, y, sx + sw, y + 18, 0x22181E3A);
                y += 18;
            } else if (setting instanceof ModeSetting mode) {
                ctx.drawTextWithShadow(textRenderer, setting.getName() + ": §f" + mode.get(), sx + 2, y + 2, 0xFF9988CC);
                if (hover) ctx.fill(sx, y, sx + sw, y + SET_H, 0x22181E3A);
                y += SET_H + 1;
            }
        }
    }

    private int getSettingsHeight(Module mod) {
        List<Setting<?>> s = mod.getSettings();
        if (s.isEmpty()) return 12;
        int h = 0;
        for (Setting<?> setting : s) h += (setting instanceof NumberSetting ? 18 : SET_H) + 1;
        return h;
    }

    private int calcPanelH(Category cat) {
        if (collapsed.getOrDefault(cat, false)) return HEADER_H + 3;
        int total = 0;
        for (Module mod : ModuleManager.byCategory(cat)) {
            total += MOD_H;
            if (expanded.get(cat) == mod) total += getSettingsHeight(mod) + 2;
        }
        return HEADER_H + Math.min(total + 5, 320);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        int profileBtnX = width - 110;
        int profileBtnY = 4;
        int profileBtnW = 100;
        int profileBtnH = 24;

        if (mx >= profileBtnX && mx <= profileBtnX + profileBtnW && my >= profileBtnY && my <= profileBtnY + profileBtnH) {
            showProfilePicker = !showProfilePicker;
            profiles = ConfigManager.listProfiles();
            return true;
        }

        if (showProfilePicker) {
            int pickerX = profileBtnX;
            int pickerY = profileBtnY + profileBtnH + 2;
            int pickerW = profileBtnW + 60;
            int py = pickerY + 4;
            int idx = 0;
            for (String p : profiles) {
                if (mx >= pickerX + 2 && mx <= pickerX + pickerW - 2 && my >= py && my <= py + 14) {
                    if (button == 0) {
                        ConfigManager.loadProfile(p);
                        showProfilePicker = false;
                        profileMsg = "Loaded profile: " + p;
                        profileMsgEnd = System.currentTimeMillis() + 2000;
                    }
                    return true;
                }
                py += 16; idx++;
            }
            if (mx >= pickerX + 2 && mx <= pickerX + pickerW - 2 && my >= py && my <= py + 14) {
                String newName = "profile" + (profiles.size() + 1);
                ConfigManager.save();
                ConfigManager.setCurrentProfile(newName);
                ConfigManager.save();
                showProfilePicker = false;
                profiles = ConfigManager.listProfiles();
                profileMsg = "Created profile: " + newName;
                profileMsgEnd = System.currentTimeMillis() + 2000;
                return true;
            }
            py += 16;
            if (mx >= pickerX + 2 && mx <= pickerX + pickerW - 2 && my >= py && my <= py + 14) {
                String cur = ConfigManager.getCurrentProfile();
                if (!"default".equals(cur)) {
                    ConfigManager.deleteProfile(cur);
                    ConfigManager.loadProfile("default");
                    showProfilePicker = false;
                    profiles = ConfigManager.listProfiles();
                    profileMsg = "Deleted profile: " + cur;
                    profileMsgEnd = System.currentTimeMillis() + 2000;
                } else {
                    profileMsg = "Cannot delete default profile";
                    profileMsgEnd = System.currentTimeMillis() + 1500;
                }
                return true;
            }
            showProfilePicker = false;
        }

        int sx = width / 2 - 80, sy = 5;
        if (mx >= sx && mx <= sx + 160 && my >= sy && my <= sy + 20) {
            typing = true;
            if (button == 1) { searchQuery = ""; typing = false; }
            return true;
        }
        typing = false;

        int tabY = 34;
        int tabX = 10;
        for (Category cat : Category.values()) {
            if (mx >= tabX && mx <= tabX + 14 && my >= tabY && my <= tabY + 14) {
                activeCategory = activeCategory == cat ? null : cat;
                return true;
            }
            tabX += 18;
        }

        for (Category cat : Category.values()) {
            int[] p = pos.get(cat);
            if (p == null) continue;
            int px = p[0], py = p[1];
            if (mx >= px && mx <= px + PANEL_W && my >= py && my <= py + HEADER_H) {
                if (button == 0) { dragCat = cat; dragOffX = (int) mx - px; dragOffY = (int) my - py; return true; }
                else { collapsed.put(cat, !collapsed.getOrDefault(cat, false)); return true; }
            }
            if (collapsed.getOrDefault(cat, false)) continue;
            List<Module> mods = ModuleManager.byCategory(cat);
            int modY = py + HEADER_H + 2;
            for (int i = 0; i < mods.size(); i++) {
                Module mod = mods.get(i);
                boolean isExpanded = expanded.get(cat) == mod;
                int rowH = MOD_H + (isExpanded ? getSettingsHeight(mod) + 2 : 0);
                if (mx >= px + 2 && mx <= px + PANEL_W - 2 && my >= modY && my <= modY + MOD_H) {
                    if (button == 0) { mod.toggle(); ConfigManager.save(); return true; }
                    else if (button == 1) { expanded.put(cat, expanded.get(cat) == mod ? null : mod); return true; }
                }
                if (isExpanded) {
                    int setY = modY + MOD_H;
                    if (my >= setY && my <= setY + getSettingsHeight(mod) + 2) {
                        handleSettingClick(mod, (int) mx, (int) my, setY, px + 5, PANEL_W - 10, button);
                        return true;
                    }
                }
                modY += rowH;
            }
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == 256) { close(); return true; }
        if (typing) {
            if (keyCode == 259 && !searchQuery.isEmpty()) { searchQuery = searchQuery.substring(0, searchQuery.length() - 1); return true; }
            if (keyCode == 257) { typing = false; return true; }
        }
        if (keyCode == 258) {
            Category[] cats = Category.values();
            int idx = activeCategory == null ? -1 : Arrays.asList(cats).indexOf(activeCategory);
            activeCategory = cats[(idx + 1) % cats.length];
            showProfilePicker = false;
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean charTyped(char chr, int modifiers) {
        if (typing && chr >= 32 && chr <= 126) { searchQuery += chr; return true; }
        return super.charTyped(chr, modifiers);
    }

    private void handleSettingClick(Module mod, int mx, int my, int setY, int sx, int sw, int button) {
        int y = setY + 2;
        for (Setting<?> setting : mod.getSettings()) {
            int h = (setting instanceof NumberSetting ? 18 : SET_H) + 1;
            if (mx >= sx && mx <= sx + sw && my >= y && my <= y + h - 1) {
                if (setting instanceof BoolSetting bool) { bool.toggle(); ConfigManager.save(); return; }
                else if (setting instanceof NumberSetting num) {
                    double min = num.getMin(), max = num.getMax();
                    int barX = sx + 2; int barW = sw - 4;
                    double pct = Math.max(0, Math.min(1, (double) (mx - barX) / barW));
                    num.load(Math.round((min + pct * (max - min)) / num.getStep()) * num.getStep());
                    ConfigManager.save(); return;
                } else if (setting instanceof ModeSetting mode) { mode.next(); ConfigManager.save(); return; }
            }
            y += h;
        }
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (dragCat != null && button == 0) {
            int[] p = pos.get(dragCat);
            if (p != null) { p[0] = MathHelper.clamp((int) mx - dragOffX, 0, width - PANEL_W); p[1] = MathHelper.clamp((int) my - dragOffY, 0, height - 40); }
            return true;
        }
        return super.mouseDragged(mx, my, button, dx, dy);
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) { dragCat = null; return super.mouseReleased(mx, my, button); }

    @Override
    public boolean mouseScrolled(double mx, double my, double hAmt, double vAmt) {
        for (Category cat : Category.values()) {
            int[] p = pos.get(cat);
            if (p == null) continue;
            if (mx >= p[0] && mx <= p[0] + PANEL_W && my >= p[1] && my <= p[1] + calcPanelH(cat)) {
                int s = scroll.getOrDefault(cat, 0);
                s = MathHelper.clamp(s + (vAmt > 0 ? -1 : 1), 0, Math.max(0, ModuleManager.byCategory(cat).size() - 8));
                scroll.put(cat, s);
                return true;
            }
        }
        return super.mouseScrolled(mx, my, hAmt, vAmt);
    }

    private float easeOut(float t) { return 1f - (1f - t) * (1f - t); }
    @Override public boolean shouldPause() { return false; }
}
