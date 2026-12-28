package io.github.lazylanexd.sheeply.mixin;

import io.github.lazylanexd.sheeply.Sheeply;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MinecraftClient.class)
public abstract class MinecraftClientMixin {
    @Shadow
    private int attackCooldown;

    @Inject(method = "doAttack", at = @At("HEAD"))
    private void sheeply$removeMissDelay(CallbackInfo callback) {
        if (Sheeply.CONFIG.noAttackCooldown) {
            attackCooldown = 0;
        }
    }
}
