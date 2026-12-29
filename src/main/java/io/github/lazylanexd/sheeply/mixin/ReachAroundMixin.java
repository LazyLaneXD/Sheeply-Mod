package io.github.lazylanexd.sheeply.mixin;

import io.github.lazylanexd.sheeply.Sheeply;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.item.BlockItem;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(MinecraftClient.class)
public abstract class ReachAroundMixin {
    @Redirect(method = "doItemUse", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/client/network/ClientPlayerInteractionManager;interactBlock(Lnet/minecraft/client/network/ClientPlayerEntity;Lnet/minecraft/client/world/ClientWorld;Lnet/minecraft/util/Hand;Lnet/minecraft/util/hit/BlockHitResult;)Lnet/minecraft/util/ActionResult;"))
    private ActionResult sheeply$placeAround(ClientPlayerInteractionManager manager,
            ClientPlayerEntity player, ClientWorld world, Hand hand, BlockHitResult hit) {
        if (!Sheeply.VANILLA.reachAroundPlacement || !player.isSneaking()
                || player.getPitch(1.0F) < 60 || !(player.getStackInHand(hand).getItem() instanceof BlockItem)
                || hit.getSide() != Direction.UP) {
            return manager.interactBlock(player, world, hand, hit);
        }
        BlockPos support = hit.getBlockPos();
        BlockState state = world.getBlockState(support);
        BlockPos below = new BlockPos(player.getX(), player.getY() - 0.1, player.getZ());
        Direction direction = player.getHorizontalFacing();
        BlockPos target = support.offset(direction);
        Vec3d point = hit.getPos();
        double edge = (point.x - support.getX() - 0.5) * direction.getOffsetX()
            + (point.z - support.getZ() - 0.5) * direction.getOffsetZ();
        if (!support.equals(below) || edge < 0.3 || !state.isFullCube(world, support)
                || !world.getBlockState(target).isAir()) {
            return manager.interactBlock(player, world, hand, hit);
        }
        double x = direction.getOffsetX() == 0 ? point.x : support.getX() + 0.5 + direction.getOffsetX() * 0.5;
        double z = direction.getOffsetZ() == 0 ? point.z : support.getZ() + 0.5 + direction.getOffsetZ() * 0.5;
        BlockHitResult side = new BlockHitResult(new Vec3d(x, support.getY() + 0.9, z), direction, support, false);
        return manager.interactBlock(player, world, hand, side);
    }
}
