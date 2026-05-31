package ru.vizclient.screen;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import ru.vizclient.core.ConfigManager;
import ru.vizclient.module.ModuleManager;
import ru.vizclient.module.impl.HudModule;

public class HudEditorScreen extends Screen {
    private DragTarget dragTarget = DragTarget.NONE;
    private int dragOffsetX;
    private int dragOffsetY;

    public HudEditorScreen() {
        super(Text.literal("HUD Editor"));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        HudModule hud = getHud();
        if (hud == null) {
            return;
        }

        int sw = this.width;
        int sh = this.height;
        context.fill(0, 0, sw, sh, 0x66000000);

        drawBox(context, "TOP BAR", hud.topBarX(), hud.topBarY(), 190, 18, 0xAA7A52CC);
        drawBox(context, "LEFT PANEL", hud.leftX(), hud.leftY(), 150, 76, 0xAA52A6CC);
        drawBox(context, "TARGET HUD", sw / 2 - 70 + hud.targetXOffset(), sh / 2 + hud.targetYOffset(), 140, 42, 0xAAC25A9A);
        drawBox(context, "MODULE LIST", sw - 150 + hud.moduleListXOffset(), hud.moduleListYOffset(), 144, 96, 0xAAA28C3A);
        drawBox(context, "WATERMARK", sw / 2 - 90 + hud.watermarkXOffset(), sh + hud.watermarkYOffset(), 180, 12, 0xAA9D6CFF);

        context.drawCenteredTextWithShadow(
                this.textRenderer,
                "HUD Editor: перетаскивай блоки мышью, ESC для выхода",
                sw / 2,
                8,
                0xFFFFFFFF
        );
    }

    private void drawBox(DrawContext context, String label, int x, int y, int w, int h, int color) {
        context.fill(x, y, x + w, y + h, color);
        context.fill(x, y, x + w, y + 1, 0xFFFFFFFF);
        context.drawTextWithShadow(this.textRenderer, label, x + 6, y + 5, 0xFFFFFFFF);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0) {
            return super.mouseClicked(mouseX, mouseY, button);
        }
        HudModule hud = getHud();
        if (hud == null) {
            return super.mouseClicked(mouseX, mouseY, button);
        }
        int sw = this.width;
        int sh = this.height;

        if (inside(mouseX, mouseY, hud.topBarX(), hud.topBarY(), 190, 18)) {
            startDrag(DragTarget.TOP, (int) mouseX - hud.topBarX(), (int) mouseY - hud.topBarY());
            return true;
        }
        if (inside(mouseX, mouseY, hud.leftX(), hud.leftY(), 150, 76)) {
            startDrag(DragTarget.LEFT, (int) mouseX - hud.leftX(), (int) mouseY - hud.leftY());
            return true;
        }
        int targetX = sw / 2 - 70 + hud.targetXOffset();
        int targetY = sh / 2 + hud.targetYOffset();
        if (inside(mouseX, mouseY, targetX, targetY, 140, 42)) {
            startDrag(DragTarget.TARGET, (int) mouseX - targetX, (int) mouseY - targetY);
            return true;
        }
        int listX = sw - 150 + hud.moduleListXOffset();
        int listY = hud.moduleListYOffset();
        if (inside(mouseX, mouseY, listX, listY, 144, 96)) {
            startDrag(DragTarget.LIST, (int) mouseX - listX, (int) mouseY - listY);
            return true;
        }
        int wmX = sw / 2 - 90 + hud.watermarkXOffset();
        int wmY = sh + hud.watermarkYOffset();
        if (inside(mouseX, mouseY, wmX, wmY, 180, 12)) {
            startDrag(DragTarget.WATERMARK, (int) mouseX - wmX, (int) mouseY - wmY);
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        HudModule hud = getHud();
        if (button != 0 || hud == null || dragTarget == DragTarget.NONE) {
            return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
        }
        int sw = this.width;
        int sh = this.height;
        int nx = (int) mouseX - dragOffsetX;
        int ny = (int) mouseY - dragOffsetY;

        switch (dragTarget) {
            case TOP -> hud.setTopBarPosition(nx, ny);
            case LEFT -> hud.setLeftPosition(nx, ny);
            case TARGET -> hud.setTargetOffset(nx - (sw / 2 - 70), ny - (sh / 2));
            case LIST -> hud.setModuleListOffset(nx - (sw - 150), ny);
            case WATERMARK -> hud.setWatermarkOffset(nx - (sw / 2 - 90), ny - sh);
            default -> { }
        }
        ConfigManager.save();
        return true;
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        dragTarget = DragTarget.NONE;
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    private void startDrag(DragTarget target, int offsetX, int offsetY) {
        this.dragTarget = target;
        this.dragOffsetX = offsetX;
        this.dragOffsetY = offsetY;
    }

    private boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx <= x + w && my >= y && my <= y + h;
    }

    private HudModule getHud() {
        return ModuleManager.get("HUD") instanceof HudModule hud ? hud : null;
    }

    private enum DragTarget {
        NONE, TOP, LEFT, TARGET, LIST, WATERMARK
    }
}
