package io.github.lazylanexd.sheeply.mixin;

import io.github.lazylanexd.sheeply.Sheeply;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerEntityModel.class)
public abstract class PlayerEntityModelMixin {
    @Inject(method = "setAngles(Lnet/minecraft/entity/LivingEntity;FFFFF)V", at = @At("TAIL"))
    private void sheeply$animateBreathing(LivingEntity entity, float limbAngle, float limbDistance,
            float animationProgress, float headYaw, float headPitch, CallbackInfo callback) {
        if (!Sheeply.CONFIG.playerAnimation || !(entity instanceof PlayerEntity)
                || entity.isSleeping() || entity.isSwimming() || entity.isFallFlying()) {
            return;
        }
        PlayerEntityModel<?> model = (PlayerEntityModel<?>) (Object) this;
        float breathe = (float) Math.sin(animationProgress * 0.025F * Sheeply.CONFIG.animationSpeed) * 0.018F;
        model.body.pitch += breathe;
        model.jacket.copyTransform(model.body);
    }
}
