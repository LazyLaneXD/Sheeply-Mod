package io.github.lazylanexd.sheeply.mixin;

import io.github.lazylanexd.sheeply.Sheeply;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.passive.HorseBaseEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class HorseSwimmingMixin {
    @Inject(method = "canBeRiddenInWater", at = @At("HEAD"), cancellable = true)
    private void sheeply$keepRiderInWater(CallbackInfoReturnable<Boolean> callback) {
        if (Sheeply.VANILLA.mountedHorseSwimming && (Object) this instanceof HorseBaseEntity) {
            callback.setReturnValue(true);
        }
    }
}
