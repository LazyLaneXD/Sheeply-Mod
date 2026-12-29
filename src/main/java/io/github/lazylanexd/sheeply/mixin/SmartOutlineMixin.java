package io.github.lazylanexd.sheeply.mixin;

import io.github.lazylanexd.sheeply.Sheeply;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.tag.BlockTags;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin(WorldRenderer.class)
public abstract class SmartOutlineMixin {
    @ModifyArgs(method = "drawBlockOutline", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/client/render/WorldRenderer;drawShapeOutline(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumer;Lnet/minecraft/util/shape/VoxelShape;DDDFFFF)V"))
    private void sheeply$highlight(Args args) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (!Sheeply.VANILLA.smartOutline || client.world == null
                || !(client.crosshairTarget instanceof BlockHitResult)) {
            return;
        }
        BlockPos pos = ((BlockHitResult) client.crosshairTarget).getBlockPos();
        if (client.world.getLightLevel(pos) > 7) {
            return;
        }
        BlockState state = client.world.getBlockState(pos);
        Block block = state.getBlock();
        if (state.isIn(BlockTags.BUTTONS) || state.isIn(BlockTags.DOORS)
                || state.isIn(BlockTags.TRAPDOORS) || state.isIn(BlockTags.SHULKER_BOXES)
                || block == Blocks.LEVER || block == Blocks.CHEST || block == Blocks.TRAPPED_CHEST
                || block == Blocks.ENDER_CHEST || block == Blocks.BARREL || block == Blocks.FURNACE
                || block == Blocks.BLAST_FURNACE || block == Blocks.SMOKER || block == Blocks.CRAFTING_TABLE
                || block == Blocks.DISPENSER || block == Blocks.DROPPER
                || block == Blocks.COAL_ORE || block == Blocks.IRON_ORE || block == Blocks.GOLD_ORE
                || block == Blocks.NETHER_GOLD_ORE || block == Blocks.DIAMOND_ORE
                || block == Blocks.EMERALD_ORE || block == Blocks.REDSTONE_ORE
                || block == Blocks.LAPIS_ORE || block == Blocks.NETHER_QUARTZ_ORE
                || block == Blocks.ANCIENT_DEBRIS) {
            args.set(6, 0.65F);
            args.set(7, 0.75F);
            args.set(8, 0.85F);
            args.set(9, 0.65F);
        }
    }
}
