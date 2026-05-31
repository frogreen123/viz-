package ru.vizclient.screen;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.text.Text;
import ru.vizclient.core.ConfigManager;
import ru.vizclient.core.VizClient;
import ru.vizclient.render.RenderUtil;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class VizTitleScreen extends Screen {
    private final List<Star> stars = new ArrayList<>();
    private final Random random = new Random();
    private long openTime;
    private float time;

    private static final String[] BTN_LABELS = {"Singleplayer", "Multiplayer", "Click GUI", "Alt Manager", "Options", "Quit"};
    private static final Runnable[] BTN_ACTIONS = new Runnable[6];

    public VizTitleScreen() {
        super(Text.literal(VizClient.CLIENT_NAME));
    }

    @Override
    protected void init() {
        openTime = System.currentTimeMillis();
        for (int i = 0; i < 80; i++) {
            stars.add(new Star(random.nextFloat() * width, random.nextFloat() * height,
                    random.nextFloat() * 2f + 0.5f, random.nextFloat() * 0.5f + 0.1f,
                    random.nextFloat() * 360f));
        }
        BTN_ACTIONS[0] = () -> client.setScreen(new SelectWorldScreen(this));
        BTN_ACTIONS[1] = () -> client.setScreen(new MultiplayerScreen(this));
        BTN_ACTIONS[2] = () -> client.setScreen(new ClickGuiScreen());
        BTN_ACTIONS[3] = () -> client.setScreen(new AltManagerScreen(this));
        BTN_ACTIONS[4] = () -> client.setScreen(new OptionsScreen(this, client.options));
        BTN_ACTIONS[5] = client::scheduleStop;
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        time += delta * 0.02f;
        float anim = Math.min(1f, (System.currentTimeMillis() - openTime) / 600f);
        float ease = 1f - (1f - anim) * (1f - anim) * (1f - anim);

        ctx.fillGradient(0, 0, width, height, 0xFF06020C, 0xFF1A0840);

        for (int i = 0; i < 16; i++) {
            float phase = time * 0.3f + i * 0.4f;
            int x = (int) (width * (0.5f + 0.5f * (float) Math.sin(phase)));
            int y = (int) (height * (0.5f + 0.4f * (float) Math.cos(phase * 0.7f)));
            int r = 60 + (int) (40 * Math.sin(phase * 1.3f));
            ctx.fill(x - r / 2, y - r / 2, x + r / 2, y + r / 2, 0x08AA88FF);
        }

        for (Star s : stars) {
            s.update(width, height, time);
            float twinkle = 0.5f + 0.5f * (float) Math.sin(time * 3f + s.phase);
            int alpha = (int) (twinkle * 0x88 * ease);
            int sz = (int) (s.size * 1.5f);
            ctx.fill((int) s.x, (int) s.y, (int) s.x + sz, (int) s.y + sz, (alpha << 24) | 0xDDCCFF);
        }

        for (int i = 0; i < stars.size(); i++) {
            Star a = stars.get(i);
            for (int j = i + 1; j < stars.size(); j++) {
                Star b = stars.get(j);
                float dx = a.x - b.x, dy = a.y - b.y;
                float dist = dx * dx + dy * dy;
                if (dist < 20000 && dist > 0) {
                    float fade = 1f - dist / 20000f;
                    float twinkle = 0.5f + 0.5f * (float) Math.sin(time * 2f + a.phase + b.phase);
                    int la = (int) (fade * twinkle * 0x44 * ease);
                    int lx1 = (int) Math.min(a.x, b.x), lx2 = (int) Math.max(a.x, b.x), ly = (int) a.y;
                    ctx.fill(lx1, ly, lx2, ly + 1, (la << 24) | 0x7C5FD5);
                }
            }
        }

        int cx = width / 2;

        float titleScale = 1.8f;
        ctx.getMatrices().push();
        ctx.getMatrices().scale(titleScale, titleScale, 1f);
        int tcx = (int) (cx / titleScale);
        int tty = (int) ((height * 0.18f) / titleScale);
        int titleAlpha = (int) (0xFF * ease);
        float glow = 0.3f + 0.3f * (float) Math.sin(time * 2f);
        ctx.drawCenteredTextWithShadow(textRenderer, "§d§lFALSE VISUALS",
                tcx, tty, (titleAlpha << 24) | 0xFFFFFF);
        ctx.getMatrices().pop();

        ctx.drawCenteredTextWithShadow(textRenderer, "§7Nursultan Edition  §8|  §7" + VizClient.FUNTIME_TAG,
                cx, (int) (height * 0.18f) + 40, ((int) (0xAA * ease) << 24) | 0xFFFFFF);
        ctx.drawCenteredTextWithShadow(textRenderer, "§8Right Shift — Click GUI  |  F6 — HUD Editor",
                cx, (int) (height * 0.18f) + 54, ((int) (0x88 * ease) << 24) | 0xFFFFFF);

        int btnW = 220;
        int btnH = 28;
        int btnGap = 6;
        int totalH = BTN_LABELS.length * btnH + (BTN_LABELS.length - 1) * btnGap;
        int startY = (int) (height * 0.38f);
        int by = startY;

        int[] accentColors = {0xFF7C5FD5, 0xFF7C5FD5, 0xFFDD00FF, 0xFF5577AA, 0xFF5577AA, 0xFFDD4444};

        for (int i = 0; i < BTN_LABELS.length; i++) {
            float delay = 0.08f * i;
            float btnAnim = Math.max(0, Math.min(1f, (anim - delay) / (1f - delay)));
            float slideX = (1f - btnAnim) * 60f;
            float slideY = (1f - btnAnim) * 20f * (1f + i * 0.03f);
            int bx = cx - btnW / 2;
            int bxi = (int) (bx + slideX);
            int byi = (int) (by + slideY);
            int bwa = (int) (btnW - slideX * 0.5f);

            boolean hover = mx >= bxi && mx <= bxi + bwa && my >= byi && my <= byi + btnH;

            int accent = accentColors[i];
            int bgColor;
            if (hover) {
                bgColor = 0xCC1A1040;
                RenderUtil.roundedRect(ctx, bxi - 2, byi - 2, bwa + 4, btnH + 4, 6, 0x227C5FD5);
            } else {
                bgColor = 0xAA0C1024;
            }
            RenderUtil.roundedRect(ctx, bxi, byi, bwa, btnH, 5, bgColor);
            ctx.fill(bxi + 2, byi + btnH - 1, bxi + bwa - 2, byi + btnH, accent);
            if (hover) {
                ctx.fill(bxi, byi, bxi + bwa, byi + 1, (accent & 0x00FFFFFF) | 0x88000000);
            }
            ctx.fill(bxi, byi + 4, bxi + 2, byi + btnH - 4, (accent & 0x00FFFFFF) | 0x88000000);

            String label = "§f" + BTN_LABELS[i];
            ctx.drawTextWithShadow(textRenderer, label, bxi + 16, byi + 8, 0xFFFFFFFF);

            by += btnH + btnGap;
        }

        String profile = "§8Profile: §7" + ConfigManager.getCurrentProfile();
        ctx.drawCenteredTextWithShadow(textRenderer, profile, cx, height - 18, ((int) (0x88 * ease) << 24) | 0xFFFFFF);

        String ver = VizClient.CLIENT_VERSION + "  §8|  §7Minecraft 1.21.1  §8|  §7Fabric";
        ctx.drawTextWithShadow(textRenderer, ver, 6, height - 14, ((int) (0x66 * anim) << 24) | 0xFFFFFF);

        if (System.currentTimeMillis() - openTime < 3000) {
            float hintAlpha = Math.min(1f, (System.currentTimeMillis() - openTime - 2000) / 500f);
            if (hintAlpha > 0) {
                ctx.drawCenteredTextWithShadow(textRenderer, "§7Click GUI — Right Shift  |  HUD Editor — F6",
                        cx, height - 36, ((int) (0x88 * hintAlpha) << 24) | 0xFFFFFF);
            }
        }

        super.render(ctx, mx, my, delta);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (button == 0) {
            int cx = width / 2;
            int btnW = 220;
            int btnH = 28;
            int btnGap = 6;
            int startY = (int) (height * 0.38f);
            int by = startY;
            for (int i = 0; i < BTN_LABELS.length; i++) {
                int bx = cx - btnW / 2;
                if (mx >= bx && mx <= bx + btnW && my >= by && my <= by + btnH) {
                    BTN_ACTIONS[i].run();
                    return true;
                }
                by += btnH + btnGap;
            }
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == 258) return true;
        if (keyCode == 257 || keyCode == 335) {
            BTN_ACTIONS[0].run();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean shouldPause() { return false; }

    private static class Star {
        float x, y, size, speed, angle, phase;
        Star(float x, float y, float size, float speed, float angle) {
            this.x = x; this.y = y; this.size = size; this.speed = speed; this.angle = angle;
            this.phase = (float) (Math.random() * 360);
        }
        void update(int w, int h, float t) {
            angle += 0.002f + speed * 0.001f;
            x += (float) Math.cos(angle + t * 0.1f) * speed * 0.4f;
            y += (float) Math.sin(angle + t * 0.08f) * speed * 0.4f;
            if (x < -15) x = w + 15; if (x > w + 15) x = -15;
            if (y < -15) y = h + 15; if (y > h + 15) y = -15;
        }
    }
}
