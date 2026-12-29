package io.github.lazylanexd.sheeply.mixin;

import io.github.lazylanexd.sheeply.Sheeply;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.nbt.NbtCompound;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemEntity.class)
public abstract class ItemFireBufferMixin {
    @Unique
    private int sheeply$fireGrace = -1;

    @Inject(method = "damage", at = @At("HEAD"), cancellable = true)
    private void sheeply$bufferFire(DamageSource source, float amount, CallbackInfoReturnable<Boolean> callback) {
        ItemEntity item = (ItemEntity) (Object) this;
        if (!item.world.isClient && Sheeply.VANILLA.itemFireBuffer && source.isFire()) {
            if (sheeply$fireGrace < 0) {
                sheeply$fireGrace = Sheeply.VANILLA.itemFireBufferTicks;
            }
            if (sheeply$fireGrace > 0) {
                callback.setReturnValue(false);
            }
        }
    }

    @Inject(method = "tick", at = @At("HEAD"))
    private void sheeply$tickFireGrace(CallbackInfo callback) {
        if (sheeply$fireGrace > 0) {
            sheeply$fireGrace--;
        }
    }

    @Inject(method = "writeCustomDataToNbt", at = @At("TAIL"))
    private void sheeply$saveFireGrace(NbtCompound nbt, CallbackInfo callback) {
        if (sheeply$fireGrace >= 0) {
            nbt.putInt("SheeplyFireGrace", sheeply$fireGrace);
        }
    }

    @Inject(method = "readCustomDataFromNbt", at = @At("TAIL"))
    private void sheeply$loadFireGrace(NbtCompound nbt, CallbackInfo callback) {
        if (nbt.contains("SheeplyFireGrace", 3)) {
            sheeply$fireGrace = Math.max(0, nbt.getInt("SheeplyFireGrace"));
        }
    }
}
