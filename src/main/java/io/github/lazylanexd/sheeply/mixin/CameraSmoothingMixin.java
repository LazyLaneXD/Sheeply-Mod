package io.github.lazylanexd.sheeply.mixin;

import io.github.lazylanexd.sheeply.Sheeply;
import net.minecraft.client.render.Camera;
import net.minecraft.entity.Entity;
import net.minecraft.world.BlockView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Camera.class)
public abstract class CameraSmoothingMixin {
    @Unique private double sheeply$distance = -1;
    @Unique private long sheeply$lastTime;
    @Unique private BlockView sheeply$area;
    @Unique private Entity sheeply$focus;
    @Unique private boolean sheeply$inverse;

    @Inject(method = "update", at = @At("HEAD"))
    private void sheeply$resetCamera(BlockView area, Entity focus, boolean thirdPerson,
            boolean inverse, float tickDelta, CallbackInfo callback) {
        if (!thirdPerson || !Sheeply.VANILLA.smoothThirdPersonCamera
                || area != sheeply$area || focus != sheeply$focus || inverse != sheeply$inverse) {
            sheeply$distance = -1;
        }
        sheeply$area = area;
        sheeply$focus = focus;
        sheeply$inverse = inverse;
    }

    @Inject(method = "clipToSpace", at = @At("RETURN"), cancellable = true)
    private void sheeply$smoothCamera(double requested, CallbackInfoReturnable<Double> callback) {
        if (!Sheeply.VANILLA.smoothThirdPersonCamera) {
            return;
        }
        double clipped = callback.getReturnValue();
        long now = System.nanoTime();
        if (sheeply$distance < 0 || clipped < sheeply$distance) {
            sheeply$distance = clipped;
        } else {
            double elapsed = Math.min(0.1, Math.max(0, (now - sheeply$lastTime) / 1_000_000_000.0));
            sheeply$distance += (clipped - sheeply$distance) * (1 - Math.exp(-elapsed * 10));
        }
        sheeply$lastTime = now;
        callback.setReturnValue(sheeply$distance);
    }
}
