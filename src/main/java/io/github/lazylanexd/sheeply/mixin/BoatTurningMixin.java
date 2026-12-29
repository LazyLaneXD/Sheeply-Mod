package io.github.lazylanexd.sheeply.mixin;

import io.github.lazylanexd.sheeply.Sheeply;
import net.minecraft.entity.vehicle.BoatEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BoatEntity.class)
public abstract class BoatTurningMixin {
    @Shadow private float yawVelocity;

    @Inject(method = "updatePaddles", at = @At("HEAD"))
    private void sheeply$dampenTurning(CallbackInfo callback) {
        if (Sheeply.VANILLA.smootherBoatTurning) {
            yawVelocity *= 0.9F;
        }
    }
}
