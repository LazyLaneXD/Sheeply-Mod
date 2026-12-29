package io.github.lazylanexd.sheeply.mixin;

import io.github.lazylanexd.sheeply.Sheeply;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LightmapTextureManager.class)
public abstract class LightmapAdjustmentMixin {
    @Shadow @Final private MinecraftClient client;
    @Unique private float sheeply$adjustment;
    @Unique private ClientWorld sheeply$world;

    @Inject(method = "tick", at = @At("TAIL"))
    private void sheeply$adjustEyes(CallbackInfo callback) {
        if (client.world != sheeply$world || client.player == null) {
            sheeply$world = client.world;
            sheeply$adjustment = 0;
        }
        if (client.world == null || client.player == null || !Sheeply.VANILLA.adaptiveEyes) {
            sheeply$adjustment = 0;
            return;
        }
        BlockPos eye = new BlockPos(client.player.getX(), client.player.getEyeY(), client.player.getZ());
        float target = client.world.getLightLevel(eye) <= 7
            ? Sheeply.VANILLA.eyeAdjustmentPercent / 100.0F : 0;
        float rate = target > sheeply$adjustment ? 0.005F : 0.025F;
        sheeply$adjustment += Math.max(-rate, Math.min(rate, target - sheeply$adjustment));
    }

    @Redirect(method = "update", at = @At(value = "FIELD",
        target = "Lnet/minecraft/client/option/GameOptions;gamma:D"))
    private double sheeply$boundedGamma(GameOptions options) {
        return options.gamma >= 1.0 ? options.gamma : Math.min(1.0, options.gamma + sheeply$adjustment);
    }
}
