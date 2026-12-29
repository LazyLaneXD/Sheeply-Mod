package io.github.lazylanexd.sheeply.mixin;

import io.github.lazylanexd.sheeply.Sheeply;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.PoweredRailBlock;
import net.minecraft.entity.vehicle.AbstractMinecartEntity;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(AbstractMinecartEntity.class)
public abstract class MinecartSpeedMixin {
    @Shadow
    protected abstract double getMaxOffRailSpeed();

    @Redirect(method = "moveOnRail", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/entity/vehicle/AbstractMinecartEntity;getMaxOffRailSpeed()D"))
    private double sheeply$poweredRailSpeed(AbstractMinecartEntity cart, BlockPos pos, BlockState state) {
        double vanilla = getMaxOffRailSpeed();
        if (Sheeply.VANILLA.fasterPoweredMinecarts && state.isOf(Blocks.POWERED_RAIL)
                && state.get(PoweredRailBlock.POWERED)) {
            return vanilla * Sheeply.VANILLA.poweredMinecartSpeedPercent / 100.0;
        }
        return vanilla;
    }
}
