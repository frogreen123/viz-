package ru.vizclient.mixin;

import net.minecraft.client.render.GameRenderer;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.vizclient.module.ModuleManager;
import ru.vizclient.module.impl.AspectRatioModule;

@Mixin(GameRenderer.class)
public class GameRendererAspectRatioMixin {

    @Inject(method = "getBasicProjectionMatrix", at = @At("TAIL"), cancellable = true)
    private void viz$aspectRatio(double fov, CallbackInfoReturnable<Matrix4f> cir) {
        if (ModuleManager.get("Aspect Ratio") instanceof AspectRatioModule module && module.isEnabled()) {
            float aspect = module.getAspect();
            if (aspect > 0.0f) {
                Matrix4f custom = new Matrix4f().setPerspective((float) Math.toRadians(fov), aspect, 0.05f, 4000.0f);
                cir.setReturnValue(custom);
            }
        }
    }
}

