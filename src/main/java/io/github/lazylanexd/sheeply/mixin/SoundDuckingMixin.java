package io.github.lazylanexd.sheeply.mixin;

import io.github.lazylanexd.sheeply.Sheeply;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.client.sound.SoundSystem;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SoundSystem.class)
public abstract class SoundDuckingMixin {
    @Shadow private int ticks;
    @Unique private final int[] sheeply$lastSound = {-1000, -1000, -1000, -1000, -1000};
    @Unique private final int[] sheeply$exposure = new int[5];
    @Unique private ClientWorld sheeply$world;

    @Inject(method = "tick()V", at = @At("TAIL"))
    private void sheeply$tickExposure(CallbackInfo callback) {
        ClientWorld world = MinecraftClient.getInstance().world;
        if (world != sheeply$world || world == null || !Sheeply.VANILLA.soundDucking) {
            sheeply$world = world;
            for (int i = 0; i < sheeply$exposure.length; i++) {
                sheeply$exposure[i] = 0;
                sheeply$lastSound[i] = -1000;
            }
            return;
        }
        for (int i = 0; i < sheeply$exposure.length; i++) {
            sheeply$exposure[i] = ticks - sheeply$lastSound[i] <= 80
                ? Math.min(400, sheeply$exposure[i] + 1)
                : Math.max(0, sheeply$exposure[i] - 2);
        }
    }

    @Inject(method = "getAdjustedVolume", at = @At("RETURN"), cancellable = true)
    private void sheeply$duckSound(SoundInstance sound, CallbackInfoReturnable<Float> callback) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (!Sheeply.VANILLA.soundDucking || client.world == null || client.player == null) {
            return;
        }
        Identifier id = sound.getId();
        if (!"minecraft".equals(id.getNamespace())) {
            return;
        }
        String path = id.getPath();
        int group = path.startsWith("weather.rain") ? 0
            : path.startsWith("block.portal.") ? 1
            : path.startsWith("block.piston.") ? 2
            : path.startsWith("block.water.") || path.startsWith("ambient.underwater.") ? 3
            : path.startsWith("entity.villager.ambient") ? 4 : -1;
        if (group < 0 || (sound.getAttenuationType() != SoundInstance.AttenuationType.NONE
                && client.player.squaredDistanceTo(sound.getX(), sound.getY(), sound.getZ()) > 256)) {
            return;
        }
        sheeply$lastSound[group] = ticks;
        float reduction = Sheeply.VANILLA.soundDuckingPercent / 100.0F * sheeply$exposure[group] / 400.0F;
        callback.setReturnValue(callback.getReturnValue() * (1.0F - reduction));
    }
}
