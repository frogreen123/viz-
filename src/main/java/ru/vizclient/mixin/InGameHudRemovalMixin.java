package ru.vizclient.mixin;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.vizclient.module.impl.RemovalsModule;

@Mixin(InGameHud.class)
public class InGameHudRemovalMixin {

    @Inject(method = "renderCrosshair", at = @At("HEAD"), cancellable = true)
    private void removeCrosshair(DrawContext context, RenderTickCounter tickCounter, CallbackInfo ci) {
        if (RemovalsModule.enabled("crosshair")) ci.cancel();
    }

    @Inject(method = "renderHotbar", at = @At("HEAD"), cancellable = true)
    private void removeHotbar(DrawContext context, RenderTickCounter tickCounter, CallbackInfo ci) {
        if (RemovalsModule.enabled("hotbar")) ci.cancel();
    }

    @Inject(method = "renderStatusEffectOverlay", at = @At("HEAD"), cancellable = true)
    private void removePotionOverlay(DrawContext context, RenderTickCounter tickCounter, CallbackInfo ci) {
        if (RemovalsModule.enabled("potionOverlay")) ci.cancel();
    }

    @Inject(method = "renderVignetteOverlay", at = @At("HEAD"), cancellable = true)
    private void removeVignette(DrawContext context, Entity entity, CallbackInfo ci) {
        if (RemovalsModule.enabled("vignette")) ci.cancel();
    }
}
