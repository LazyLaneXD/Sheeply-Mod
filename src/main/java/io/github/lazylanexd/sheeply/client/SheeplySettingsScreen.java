package io.github.lazylanexd.sheeply.client;

import io.github.lazylanexd.sheeply.Sheeply;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.LiteralText;

public final class SheeplySettingsScreen extends Screen {
    private final Screen parent;

    public SheeplySettingsScreen(Screen parent) {
        super(new LiteralText("Sheeply Settings"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int buttonWidth = Math.min(150, (width - 30) / 2);
        int left = width / 2 - buttonWidth - 5;
        int right = width / 2 + 5;
        int y = Math.max(25, height / 2 - 75);
        addButton(new ButtonWidget(left, y, buttonWidth, 20, label("Water splash", Sheeply.CONFIG.waterSplash), button -> {
            Sheeply.CONFIG.waterSplash = !Sheeply.CONFIG.waterSplash;
            button.setMessage(label("Water splash", Sheeply.CONFIG.waterSplash));
            Sheeply.CONFIG.save();
        }));
        addButton(new ButtonWidget(left, y + 24, buttonWidth, 20, label("Water movement", Sheeply.CONFIG.waterMovement), button -> {
            Sheeply.CONFIG.waterMovement = !Sheeply.CONFIG.waterMovement;
            button.setMessage(label("Water movement", Sheeply.CONFIG.waterMovement));
            Sheeply.CONFIG.save();
        }));
        addButton(new ButtonWidget(left, y + 48, buttonWidth, 20, label("Rain splashes", Sheeply.CONFIG.rainSplash), button -> {
            Sheeply.CONFIG.rainSplash = !Sheeply.CONFIG.rainSplash;
            button.setMessage(label("Rain splashes", Sheeply.CONFIG.rainSplash));
            Sheeply.CONFIG.save();
        }));
        addButton(new ButtonWidget(left, y + 72, buttonWidth, 20, label("Wet ground", Sheeply.CONFIG.wetGround), button -> {
            Sheeply.CONFIG.wetGround = !Sheeply.CONFIG.wetGround;
            button.setMessage(label("Wet ground", Sheeply.CONFIG.wetGround));
            Sheeply.CONFIG.save();
        }));
        addButton(new ButtonWidget(left, y + 96, buttonWidth, 20, label("Sun rays", Sheeply.CONFIG.sunRays), button -> {
            Sheeply.CONFIG.sunRays = !Sheeply.CONFIG.sunRays;
            button.setMessage(label("Sun rays", Sheeply.CONFIG.sunRays));
            Sheeply.CONFIG.save();
        }));
        addButton(new ButtonWidget(right, y, buttonWidth, 20, label("Player breathing", Sheeply.CONFIG.playerAnimation), button -> {
            Sheeply.CONFIG.playerAnimation = !Sheeply.CONFIG.playerAnimation;
            button.setMessage(label("Player breathing", Sheeply.CONFIG.playerAnimation));
            Sheeply.CONFIG.save();
        }));
        addButton(new ButtonWidget(right, y + 24, buttonWidth, 20, label("No attack cooldown", Sheeply.CONFIG.noAttackCooldown), button -> {
            Sheeply.CONFIG.noAttackCooldown = !Sheeply.CONFIG.noAttackCooldown;
            button.setMessage(label("No attack cooldown", Sheeply.CONFIG.noAttackCooldown));
            Sheeply.CONFIG.save();
        }));
        addButton(new ButtonWidget(right, y + 48, buttonWidth, 20, number("Effect density", Sheeply.CONFIG.effectDensity), button -> {
            Sheeply.CONFIG.effectDensity = Sheeply.CONFIG.effectDensity % 5 + 1;
            button.setMessage(number("Effect density", Sheeply.CONFIG.effectDensity));
            Sheeply.CONFIG.save();
        }));
        addButton(new ButtonWidget(right, y + 72, buttonWidth, 20, number("Wetness strength", Sheeply.CONFIG.wetGroundStrength), button -> {
            Sheeply.CONFIG.wetGroundStrength = Sheeply.CONFIG.wetGroundStrength % 5 + 1;
            button.setMessage(number("Wetness strength", Sheeply.CONFIG.wetGroundStrength));
            Sheeply.CONFIG.save();
        }));
        addButton(new ButtonWidget(right, y + 96, buttonWidth, 20, number("Sun ray strength", Sheeply.CONFIG.sunRayStrength), button -> {
            Sheeply.CONFIG.sunRayStrength = Sheeply.CONFIG.sunRayStrength % 5 + 1;
            button.setMessage(number("Sun ray strength", Sheeply.CONFIG.sunRayStrength));
            Sheeply.CONFIG.save();
        }));
        addButton(new ButtonWidget(left, y + 120, buttonWidth, 20, wettingLabel(), button -> {
            Sheeply.CONFIG.wettingSeconds = Sheeply.CONFIG.wettingSeconds >= 120
                ? 5 : Math.min(120, Sheeply.CONFIG.wettingSeconds + 5);
            button.setMessage(wettingLabel());
            Sheeply.CONFIG.save();
        }));
        addButton(new ButtonWidget(right, y + 120, buttonWidth, 20, number("Particle speed", Sheeply.CONFIG.particleSpeed), button -> {
            Sheeply.CONFIG.particleSpeed = Sheeply.CONFIG.particleSpeed % 5 + 1;
            button.setMessage(number("Particle speed", Sheeply.CONFIG.particleSpeed));
            Sheeply.CONFIG.save();
        }));
        addButton(new ButtonWidget(left, y + 144, buttonWidth, 20, number("Animation speed", Sheeply.CONFIG.animationSpeed), button -> {
            Sheeply.CONFIG.animationSpeed = Sheeply.CONFIG.animationSpeed % 5 + 1;
            button.setMessage(number("Animation speed", Sheeply.CONFIG.animationSpeed));
            Sheeply.CONFIG.save();
        }));
        addButton(new ButtonWidget(right, y + 144, buttonWidth, 20, new LiteralText("Done"),
            button -> client.openScreen(parent)));
    }

    private LiteralText label(String name, boolean enabled) {
        return new LiteralText(name + ": " + (enabled ? "ON" : "OFF"));
    }

    private LiteralText number(String name, int value) {
        return new LiteralText(name + ": " + value);
    }

    private LiteralText wettingLabel() {
        return new LiteralText("Wetting time: " + Sheeply.CONFIG.wettingSeconds + "s");
    }

    @Override
    public void onClose() {
        client.openScreen(parent);
    }

    @Override
    public void render(MatrixStack matrices, int mouseX, int mouseY, float delta) {
        renderBackground(matrices);
        drawCenteredText(matrices, textRenderer, title, width / 2, Math.max(8, height / 2 - 95), 0xFFFFFF);
        super.render(matrices, mouseX, mouseY, delta);
    }
}
