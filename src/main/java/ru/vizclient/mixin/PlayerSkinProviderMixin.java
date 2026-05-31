package ru.vizclient.mixin;

import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.util.SkinTextures;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractClientPlayerEntity.class)
public class PlayerSkinProviderMixin {
    private static final Identifier CUSTOM_CAPE = Identifier.of("vizclient", "textures/capes/cape.png");

    @Inject(method = "getSkinTextures", at = @At("RETURN"), cancellable = true)
    private void injectCustomCape(CallbackInfoReturnable<SkinTextures> cir) {
        SkinTextures oldTextures = cir.getReturnValue();
        
        if (oldTextures != null) {
            // Создаем обновленный объект SkinTextures, подменяя стандартный плащ на наш
            SkinTextures newTextures = new SkinTextures(
                oldTextures.texture(),
                oldTextures.textureUrl(),
                CUSTOM_CAPE, // Наш кастомный плащ!
                oldTextures.elytraTexture(),
                oldTextures.model(),
                oldTextures.secure()
            );
            cir.setReturnValue(newTextures);
        }
    }
}