package io.github.lazylanexd.sheeply.client;

import io.github.lazylanexd.sheeply.Sheeply;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.tag.FluidTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Heightmap;
import org.lwjgl.glfw.GLFW;

public final class SheeplyClient implements ClientModInitializer {
    private ClientWorld lastWorld;
    private boolean wasInWater;
    private int ticks;

    @Override
    public void onInitializeClient() {
        SheeplyVisuals visuals = new SheeplyVisuals();
        WorldRenderEvents.AFTER_TRANSLUCENT.register(context ->
            runSheeplyEffect(() -> visuals.render(context)));
        KeyBinding settings = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.sheeply.settings", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_N, "key.categories.sheeply"));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (settings.wasPressed()) {
                if (client.currentScreen == null) {
                    client.openScreen(new SheeplySettingsScreen(null));
                }
            }
            runSheeplyEffect(() -> {
                tickEffects(client);
                visuals.tick(client);
            });
        });
    }

    private static void runSheeplyEffect(Runnable effect) {
        try {
            effect.run();
        } catch (RuntimeException cause) {
            throw new IllegalStateException(
                "Sheeply effect failed. Mod isn’t friendly enough with Sheeply may be a cause; see the original error.", cause);
        }
    }

    private void tickEffects(MinecraftClient client) {
        ClientWorld world = client.world;
        if (world == null || client.player == null) {
            lastWorld = null;
            wasInWater = false;
            return;
        }
        if (world != lastWorld) {
            lastWorld = world;
            wasInWater = client.player.isTouchingWater();
            ticks = 0;
        }
        ticks++;
        boolean inWater = client.player.isTouchingWater();
        double particleSpeed = Sheeply.CONFIG.particleSpeed / 3.0;
        if (inWater && !wasInWater && Sheeply.CONFIG.waterSplash) {
            BlockPos surface = client.player.getBlockPos();
            for (int i = 0; i < 4 && world.getFluidState(surface.up()).isIn(FluidTags.WATER); i++) {
                surface = surface.up();
            }
            double splashY = world.getFluidState(surface).isIn(FluidTags.WATER)
                ? surface.getY() + world.getFluidState(surface).getHeight(world, surface)
                : client.player.getY() + 0.1;
            for (int i = 0; i < Sheeply.CONFIG.effectDensity * 8; i++) {
                double angle = world.random.nextDouble() * Math.PI * 2;
                double radius = world.random.nextDouble() * 0.7;
                // Vanilla splash particles use the horizontal velocity only when Y velocity is zero.
                world.addParticle(ParticleTypes.SPLASH,
                    client.player.getX() + Math.cos(angle) * radius,
                    splashY,
                    client.player.getZ() + Math.sin(angle) * radius,
                    Math.cos(angle) * 0.12 * particleSpeed,
                    0,
                    Math.sin(angle) * 0.12 * particleSpeed);
            }
        }
        if (inWater && Sheeply.CONFIG.waterMovement && ticks % 4 == 0
                && client.player.getVelocity().x * client.player.getVelocity().x
                    + client.player.getVelocity().z * client.player.getVelocity().z > 0.0025) {
            for (int i = 0; i < Sheeply.CONFIG.effectDensity; i++) {
                world.addParticle(ParticleTypes.BUBBLE,
                    client.player.getX() + (world.random.nextDouble() - 0.5) * 0.6,
                    client.player.getY() + 0.2,
                    client.player.getZ() + (world.random.nextDouble() - 0.5) * 0.6,
                    0, 0.03 * particleSpeed, 0);
            }
        }
        wasInWater = inWater;
        if (Sheeply.CONFIG.rainSplash && world.isRaining() && ticks % 2 == 0) {
            for (int i = 0; i < Sheeply.CONFIG.effectDensity * 2; i++) {
                int x = client.player.getBlockPos().getX() + world.random.nextInt(25) - 12;
                int z = client.player.getBlockPos().getZ() + world.random.nextInt(25) - 12;
                if (!world.isChunkLoaded(x >> 4, z >> 4)) {
                    continue;
                }
                int y = world.getTopY(Heightmap.Type.MOTION_BLOCKING, x, z);
                BlockPos pos = new BlockPos(x, y, z);
                if (Math.abs(y - client.player.getY()) < 12 && world.hasRain(pos)) {
                    world.addParticle(ParticleTypes.SPLASH, x + world.random.nextDouble(),
                        y + 0.05, z + world.random.nextDouble(), 0, 0, 0);
                }
            }
        }
    }
}
