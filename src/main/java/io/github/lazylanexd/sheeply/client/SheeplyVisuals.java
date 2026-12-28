package io.github.lazylanexd.sheeply.client;

import com.mojang.blaze3d.systems.RenderSystem;
import io.github.lazylanexd.sheeply.Sheeply;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Matrix4f;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3f;
import net.minecraft.world.Heightmap;
import net.minecraft.world.biome.Biome;
import org.lwjgl.opengl.GL11;

public final class SheeplyVisuals {
    private final List<BlockPos> wetSurfaces = new ArrayList<>();
    private final List<BlockPos> pendingSurfaces = new ArrayList<>();
    private ClientWorld world;
    private BlockPos scanCenter;
    private int scanRadius;
    private int scanX;
    private float wetness;
    private int ticks;

    public void tick(MinecraftClient client) {
        if (client.world != world || client.player == null) {
            world = client.world;
            wetness = 0;
            ticks = 0;
            wetSurfaces.clear();
            pendingSurfaces.clear();
            scanCenter = null;
        }
        if (world == null || client.player == null) {
            return;
        }
        ticks++;
        float step = 1.0F / (20.0F * Sheeply.CONFIG.wettingSeconds);
        wetness = Math.max(0, Math.min(1, wetness + (world.isRaining() ? step : -step)));
        if (!Sheeply.CONFIG.wetGround || wetness <= 0) {
            wetSurfaces.clear();
            pendingSurfaces.clear();
            scanCenter = null;
            return;
        }
        if (scanCenter == null && ticks % 20 == 1) {
            scanCenter = client.player.getBlockPos();
            scanRadius = 3 + Sheeply.CONFIG.effectDensity;
            scanX = scanCenter.getX() - scanRadius;
            pendingSurfaces.clear();
        }
        if (scanCenter == null) {
            return;
        }
        for (int z = scanCenter.getZ() - scanRadius; z <= scanCenter.getZ() + scanRadius; z++) {
            if (!world.isChunkLoaded(scanX >> 4, z >> 4)) {
                continue;
            }
            int y = world.getTopY(Heightmap.Type.MOTION_BLOCKING, scanX, z);
            BlockPos top = new BlockPos(scanX, y, z);
            BlockPos block = top.down();
            Biome biome = world.getBiome(top);
            if (Math.abs(y - scanCenter.getY()) > 8 || !world.isSkyVisible(top)
                    || biome.getPrecipitation() != Biome.Precipitation.RAIN
                    || biome.getTemperature(top) < 0.15F) {
                continue;
            }
            BlockState state = world.getBlockState(block);
            if (state.getFluidState().isEmpty() && state.isFullCube(world, block)) {
                pendingSurfaces.add(top);
            }
        }
        if (++scanX > scanCenter.getX() + scanRadius) {
            wetSurfaces.clear();
            wetSurfaces.addAll(pendingSurfaces);
            scanCenter = null;
        }
    }

    public void render(WorldRenderContext context) {
        if (context.world() != world || world == null) {
            return;
        }
        if (Sheeply.CONFIG.wetGround && wetness > 0 && !wetSurfaces.isEmpty()) {
            renderWetGround(context);
        }
        if (Sheeply.CONFIG.sunRays && world.getDimension().hasSkyLight()
                && !world.getDimension().hasCeiling()) {
            renderSunRays(context);
        }
    }

    private void renderWetGround(WorldRenderContext context) {
        MatrixStack matrices = context.matrixStack();
        Vec3d camera = context.camera().getPos();
        matrices.push();
        matrices.translate(-camera.x, -camera.y, -camera.z);
        Matrix4f matrix = matrices.peek().getModel();
        startTranslucent();
        BufferBuilder buffer = Tessellator.getInstance().getBuffer();
        buffer.begin(GL11.GL_QUADS, VertexFormats.POSITION_COLOR);
        float alpha = wetness * Sheeply.CONFIG.wetGroundStrength * 0.035F;
        for (BlockPos pos : wetSurfaces) {
            float x = pos.getX(), y = pos.getY() + 0.005F, z = pos.getZ();
            buffer.vertex(matrix, x, y, z).color(0.65F, 0.75F, 0.85F, alpha).next();
            buffer.vertex(matrix, x, y, z + 1).color(0.65F, 0.75F, 0.85F, alpha).next();
            buffer.vertex(matrix, x + 1, y, z + 1).color(0.65F, 0.75F, 0.85F, alpha).next();
            buffer.vertex(matrix, x + 1, y, z).color(0.65F, 0.75F, 0.85F, alpha).next();
        }
        Tessellator.getInstance().draw();
        endTranslucent();
        matrices.pop();
    }

    private void renderSunRays(WorldRenderContext context) {
        float angle = world.getSkyAngle(context.tickDelta());
        float daylight = (float) Math.cos(angle * Math.PI * 2);
        float strength = Math.max(0, daylight) * (1 - world.getRainGradient(context.tickDelta()));
        if (strength <= 0.01F) {
            return;
        }
        MatrixStack matrices = context.matrixStack();
        matrices.push();
        matrices.multiply(Vec3f.POSITIVE_Y.getDegreesQuaternion(-90));
        matrices.multiply(Vec3f.POSITIVE_X.getDegreesQuaternion(angle * 360));
        Matrix4f matrix = matrices.peek().getModel();
        startTranslucent();
        BufferBuilder buffer = Tessellator.getInstance().getBuffer();
        buffer.begin(GL11.GL_TRIANGLES, VertexFormats.POSITION_COLOR);
        float alpha = strength * Sheeply.CONFIG.sunRayStrength * 0.025F;
        for (int i = 0; i < 16; i++) {
            double direction = i * Math.PI / 8;
            float cx = (float) Math.cos(direction), cz = (float) Math.sin(direction);
            float px = -cz, pz = cx;
            buffer.vertex(matrix, cx * 13 + px * 2.5F, 100, cz * 13 + pz * 2.5F)
                .color(1.0F, 0.88F, 0.62F, alpha).next();
            buffer.vertex(matrix, cx * 13 - px * 2.5F, 100, cz * 13 - pz * 2.5F)
                .color(1.0F, 0.88F, 0.62F, alpha).next();
            buffer.vertex(matrix, cx * 45, 100, cz * 45)
                .color(1.0F, 0.88F, 0.62F, 0.0F).next();
        }
        Tessellator.getInstance().draw();
        endTranslucent();
        matrices.pop();
    }

    private void startTranslucent() {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableTexture();
        RenderSystem.disableCull();
        RenderSystem.disableAlphaTest();
        RenderSystem.depthMask(false);
    }

    private void endTranslucent() {
        RenderSystem.depthMask(true);
        RenderSystem.enableAlphaTest();
        RenderSystem.enableCull();
        RenderSystem.enableTexture();
        RenderSystem.disableBlend();
    }
}
