package io.github.lazylanexd.sheeply.mixin;

import io.github.lazylanexd.sheeply.Sheeply;
import java.util.UUID;
import net.minecraft.entity.ItemEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.network.ServerPlayerInteractionManager;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerPlayerInteractionManager.class)
public abstract class MiningPickupMixin {
    @Shadow public ServerWorld world;
    @Shadow public ServerPlayerEntity player;

    @Inject(method = "tryBreakBlock", at = @At("RETURN"))
    private void sheeply$pullMinedDrops(BlockPos pos, CallbackInfoReturnable<Boolean> callback) {
        if ((!Sheeply.VANILLA.miningPickupAssist && !Sheeply.VANILLA.miningDropClumping)
                || !callback.getReturnValue()
                || player.isSpectator() || player.getServerWorld() != world) {
            return;
        }
        Vec3d eye = new Vec3d(player.getX(), player.getEyeY(), player.getZ());
        Vec3d towardBlock = Vec3d.ofCenter(pos).subtract(eye);
        if (towardBlock.lengthSquared() > 36
                || player.getRotationVec(1).dotProduct(towardBlock.normalize()) < 0.6) {
            return;
        }
        int merges = 0;
        for (ItemEntity item : world.getEntitiesByClass(ItemEntity.class, new Box(pos).expand(1.0),
                item -> !item.removed)) {
            if (Sheeply.VANILLA.miningDropClumping && merges++ < 16) {
                ((ItemMergeInvoker) item).sheeply$tryMerge();
            }
            if (!Sheeply.VANILLA.miningPickupAssist || item.removed) {
                continue;
            }
            UUID owner = item.getOwner();
            if (owner != null && !owner.equals(player.getUuid())) {
                continue;
            }
            Vec3d direction = player.getPos().add(0, 0.6, 0).subtract(item.getPos());
            if (direction.lengthSquared() > 0.01 && direction.lengthSquared() < 36) {
                Vec3d pull = direction.normalize().multiply(0.10);
                item.addVelocity(pull.x, pull.y, pull.z);
                item.velocityDirty = true;
            }
        }
    }
}
