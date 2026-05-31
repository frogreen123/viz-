package ru.vizclient.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ChatScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.vizclient.hud.ChatOverlayConfig;
import ru.vizclient.hud.DragState;
import ru.vizclient.render.RenderUtil;

@Mixin(ChatScreen.class)
public class ChatScreenMixin {

    @Inject(method = "render", at = @At("TAIL"))
    private void viz$renderOverlayZone(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        if (DragState.draggingOverlay) {
            int sw = MinecraftClient.getInstance().getWindow().getScaledWidth();
            int sh = MinecraftClient.getInstance().getWindow().getScaledHeight();
            ChatOverlayConfig.x = Math.max(0, Math.min(sw - ChatOverlayConfig.width, mouseX - DragState.dragStartX));
            ChatOverlayConfig.y = Math.max(0, Math.min(sh - ChatOverlayConfig.height, mouseY - DragState.dragStartY));
        }

        int x = ChatOverlayConfig.x;
        int y = ChatOverlayConfig.y;
        int w = ChatOverlayConfig.width;
        int h = ChatOverlayConfig.height;

        boolean hovered = mouseX >= x && mouseX < x + w && mouseY >= y && mouseY < y + h;
        int boxBg = hovered || DragState.draggingOverlay ? 0x667755AA : 0x337755AA;

        RenderUtil.roundedRect(context, x, y, w, h, 4, boxBg);
        context.drawBorder(x, y, w, h, 0xFF9966FF);
        context.drawTextWithShadow(MinecraftClient.getInstance().textRenderer, "HUD Zone", x + 6, y + (h / 2) - 4, 0xFFEEEEEE);
    }
}
