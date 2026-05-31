package ru.vizclient.mixin;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.vizclient.hud.DynamicIsland;
import ru.vizclient.render.HudOverlay;

@Mixin(InGameHud.class)
public class InGameHudMixin {

    @Inject(method = "render", at = @At("RETURN"))
    private void viz$renderOverlay(DrawContext context, RenderTickCounter tickCounter, CallbackInfo ci) {
        HudOverlay.render(context);
        DynamicIsland.draw(context);
    }
}
