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
        int x = width / 2 - 100;
        int y = height / 2 - 65;
        addButton(new ButtonWidget(x, y, 200, 20, label("Water entry splash", Sheeply.CONFIG.waterSplash), button -> {
            Sheeply.CONFIG.waterSplash = !Sheeply.CONFIG.waterSplash;
            button.setMessage(label("Water entry splash", Sheeply.CONFIG.waterSplash));
            Sheeply.CONFIG.save();
        }));
        addButton(new ButtonWidget(x, y + 24, 200, 20, label("Water movement", Sheeply.CONFIG.waterMovement), button -> {
            Sheeply.CONFIG.waterMovement = !Sheeply.CONFIG.waterMovement;
            button.setMessage(label("Water movement", Sheeply.CONFIG.waterMovement));
            Sheeply.CONFIG.save();
        }));
        addButton(new ButtonWidget(x, y + 48, 200, 20, label("Rain splashes", Sheeply.CONFIG.rainSplash), button -> {
            Sheeply.CONFIG.rainSplash = !Sheeply.CONFIG.rainSplash;
            button.setMessage(label("Rain splashes", Sheeply.CONFIG.rainSplash));
            Sheeply.CONFIG.save();
        }));
        addButton(new ButtonWidget(x, y + 72, 200, 20, label("No attack cooldown", Sheeply.CONFIG.noAttackCooldown), button -> {
            Sheeply.CONFIG.noAttackCooldown = !Sheeply.CONFIG.noAttackCooldown;
            button.setMessage(label("No attack cooldown", Sheeply.CONFIG.noAttackCooldown));
            Sheeply.CONFIG.save();
        }));
        addButton(new ButtonWidget(x, y + 96, 200, 20, densityLabel(), button -> {
            Sheeply.CONFIG.effectDensity = Sheeply.CONFIG.effectDensity % 5 + 1;
            button.setMessage(densityLabel());
            Sheeply.CONFIG.save();
        }));
        addButton(new ButtonWidget(x, y + 120, 200, 20, new LiteralText("Done"),
            button -> client.openScreen(parent)));
    }

    private LiteralText label(String name, boolean enabled) {
        return new LiteralText(name + ": " + (enabled ? "ON" : "OFF"));
    }

    private LiteralText densityLabel() {
        return new LiteralText("Effect density: " + Sheeply.CONFIG.effectDensity);
    }

    @Override
    public void render(MatrixStack matrices, int mouseX, int mouseY, float delta) {
        renderBackground(matrices);
        drawCenteredText(matrices, textRenderer, title, width / 2, height / 2 - 85, 0xFFFFFF);
        super.render(matrices, mouseX, mouseY, delta);
    }
}
