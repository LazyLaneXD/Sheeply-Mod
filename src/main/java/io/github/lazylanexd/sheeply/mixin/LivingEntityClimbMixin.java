package io.github.lazylanexd.sheeply.mixin;

import io.github.lazylanexd.sheeply.Sheeply;
import net.minecraft.block.Blocks;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityClimbMixin {
    @Inject(method = "applyClimbingSpeed", at = @At("RETURN"), cancellable = true)
    private void sheeply$slide(Vec3d velocity, CallbackInfoReturnable<Vec3d> callback) {
        LivingEntity entity = (LivingEntity) (Object) this;
        if (Sheeply.VANILLA.fastLadderSlide && entity instanceof PlayerEntity
                && entity.isSneaking() && entity.isClimbing()
                && !entity.world.getBlockState(entity.getBlockPos()).isOf(Blocks.SCAFFOLDING)) {
            Vec3d result = callback.getReturnValue();
            entity.fallDistance = 0;
            callback.setReturnValue(new Vec3d(result.x, -0.22, result.z));
        }
    }
}
