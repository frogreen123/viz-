package ru.vizclient.mixin;

import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import org.joml.Quaternionf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.vizclient.module.ModuleManager;
import ru.vizclient.module.impl.ViewModelModule;

@Mixin(HeldItemRenderer.class)
public class HeldItemRendererMixin {

    private static final ThreadLocal<Arm> ACTIVE_MAIN_ARM = new ThreadLocal<>();

    @Inject(method = "renderFirstPersonItem", at = @At("HEAD"))
    private void viz$viewModel(AbstractClientPlayerEntity player, float tickDelta, float pitch, Hand hand, float swingProgress,
                               ItemStack item, float equipProgress, MatrixStack matrices, VertexConsumerProvider vertexConsumers,
                               int light, CallbackInfo ci) {
        if (!(ModuleManager.get("View Model") instanceof ViewModelModule module) || !module.isEnabled()) {
            return;
        }

        Arm mainArm = player.getMainArm();
        ACTIVE_MAIN_ARM.set(mainArm);

        Arm armSide = (hand == Hand.MAIN_HAND) ? mainArm : (mainArm == Arm.RIGHT ? Arm.LEFT : Arm.RIGHT);
        boolean isMainSide = armSide == mainArm;
        boolean enabled = isMainSide ? module.isMainEnabled() : module.isOffEnabled();
        if (!enabled) {
            return;
        }

        float sign = armSide == Arm.RIGHT ? 1.0f : -1.0f;
        float offsetX = isMainSide ? module.getMainOffsetX() : module.getOffOffsetX();
        float offsetY = isMainSide ? module.getMainOffsetY() : module.getOffOffsetY();
        float offsetZ = isMainSide ? module.getMainOffsetZ() : module.getOffOffsetZ();
        float scale = isMainSide ? module.getMainScale() : module.getOffScale();

        matrices.translate(offsetX * sign, offsetY, offsetZ);
        matrices.scale(scale, scale, scale);
    }

    @Inject(method = "renderFirstPersonItem", at = @At("TAIL"))
    private void viz$clearMainArm(AbstractClientPlayerEntity player, float tickDelta, float pitch, Hand hand, float swingProgress,
                                  ItemStack item, float equipProgress, MatrixStack matrices, VertexConsumerProvider vertexConsumers,
                                  int light, CallbackInfo ci) {
        ACTIVE_MAIN_ARM.remove();
    }

    @Inject(method = "applySwingOffset", at = @At("HEAD"), cancellable = true)
    private void viz$customSwing(MatrixStack matrices, Arm arm, float swingProgress, CallbackInfo ci) {
        if (!(ModuleManager.get("View Model") instanceof ViewModelModule module) || !module.isEnabled()) {
            return;
        }

        Arm mainArm = ACTIVE_MAIN_ARM.get();
        if (mainArm == null) {
            return;
        }

        boolean isMainSide = arm == mainArm;
        boolean enabled = isMainSide ? module.isMainEnabled() : module.isOffEnabled();
        if (!enabled) {
            return;
        }

        float power = isMainSide ? module.getMainSwingPower() : module.getOffSwingPower();
        float speed = isMainSide ? module.getMainSwingSpeed() : module.getOffSwingSpeed();
        String style = isMainSide ? module.getMainSwingStyle() : module.getOffSwingStyle();

        float sign = arm == Arm.RIGHT ? 1.0f : -1.0f;
        float sp = swingProgress * speed;
        float clamped = MathHelper.clamp(sp, 0.0f, 1.0f);

        float f = MathHelper.sin(MathHelper.sqrt(clamped) * (float) Math.PI);
        float g = MathHelper.sin(sp * (float) Math.PI);

        // Cancel vanilla swing and apply our own curve.
        ci.cancel();

        switch (style) {
            case "Pop" -> {
                matrices.translate(0.0f, Math.max(0.0f, g) * -0.25f * power, 0.0f);
                matrices.multiply(new Quaternionf().rotateZ(sign * f * 0.9f * power));
                matrices.multiply(new Quaternionf().rotateX(sign * f * -0.25f * power));
            }
            case "Slide" -> {
                matrices.translate(sign * f * 0.18f * power, Math.max(0.0f, g) * -0.15f * power, 0.0f);
                matrices.multiply(new Quaternionf().rotateZ(sign * f * 0.7f * power));
                matrices.multiply(new Quaternionf().rotateX(sign * g * 0.15f * power));
            }
            default -> {
                matrices.translate(0.0f, Math.max(0.0f, g) * -0.2f * power, 0.0f);
                matrices.multiply(new Quaternionf().rotateZ(sign * f * 0.75f * power));
                matrices.multiply(new Quaternionf().rotateX(sign * f * -0.2f * power));
            }
        }
    }
}
