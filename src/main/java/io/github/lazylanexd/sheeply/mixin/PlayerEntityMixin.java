package io.github.lazylanexd.sheeply.mixin;

import io.github.lazylanexd.sheeply.Sheeply;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerEntity.class)
public abstract class PlayerEntityMixin {
    @Inject(method = "getAttackCooldownProgress", at = @At("HEAD"), cancellable = true)
    private void sheeply$removeAttackCooldown(float baseTime, CallbackInfoReturnable<Float> callback) {
        if (Sheeply.CONFIG.noAttackCooldown) {
            callback.setReturnValue(1.0F);
        }
    }
}
