package io.github.lazylanexd.sheeply;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class SheeplyConfig {
    private static final Logger LOGGER = LogManager.getLogger("Sheeply");
    private final Path path = FabricLoader.getInstance().getConfigDir().resolve("sheeply.properties");
    public boolean waterSplash = true;
    public boolean waterMovement = true;
    public boolean rainSplash = true;
    public boolean wetGround = true;
    public boolean sunRays = true;
    public boolean playerAnimation = true;
    public volatile boolean noAttackCooldown = true;
    public int effectDensity = 3;
    public int wetGroundStrength = 3;
    public int sunRayStrength = 3;
    public int particleSpeed = 3;
    public int wettingSeconds = 35;
    public int animationSpeed = 3;

    public void load() {
        if (!Files.isRegularFile(path)) {
            return;
        }
        Properties properties = new Properties();
        try (InputStream input = Files.newInputStream(path)) {
            properties.load(input);
            waterSplash = readBoolean(properties, "waterSplash", waterSplash);
            waterMovement = readBoolean(properties, "waterMovement", waterMovement);
            rainSplash = readBoolean(properties, "rainSplash", rainSplash);
            wetGround = readBoolean(properties, "wetGround", wetGround);
            sunRays = readBoolean(properties, "sunRays", sunRays);
            playerAnimation = readBoolean(properties, "playerAnimation", playerAnimation);
            noAttackCooldown = readBoolean(properties, "noAttackCooldown", noAttackCooldown);
            effectDensity = readInt(properties, "effectDensity", effectDensity, 1, 5);
            int legacyStrength = readInt(properties, "visualStrength", 3, 1, 5);
            wetGroundStrength = readInt(properties, "wetGroundStrength", legacyStrength, 1, 5);
            sunRayStrength = readInt(properties, "sunRayStrength", legacyStrength, 1, 5);
            particleSpeed = readInt(properties, "particleSpeed", particleSpeed, 1, 5);
            wettingSeconds = readInt(properties, "wettingSeconds", wettingSeconds, 5, 120);
            animationSpeed = readInt(properties, "animationSpeed", animationSpeed, 1, 5);
        } catch (IOException | IllegalArgumentException e) {
            LOGGER.warn("Could not read Sheeply settings from {}", path, e);
        }
    }

    private int readInt(Properties properties, String key, int fallback, int min, int max) {
        try {
            return Math.max(min, Math.min(max, Integer.parseInt(
                properties.getProperty(key, Integer.toString(fallback)))));
        } catch (NumberFormatException e) {
            LOGGER.warn("Invalid Sheeply setting {}; using {}", key, fallback);
            return fallback;
        }
    }

    private boolean readBoolean(Properties properties, String key, boolean fallback) {
        String value = properties.getProperty(key);
        return "true".equalsIgnoreCase(value) ? true
            : "false".equalsIgnoreCase(value) ? false : fallback;
    }

    public void save() {
        Properties properties = new Properties();
        properties.setProperty("waterSplash", Boolean.toString(waterSplash));
        properties.setProperty("waterMovement", Boolean.toString(waterMovement));
        properties.setProperty("rainSplash", Boolean.toString(rainSplash));
        properties.setProperty("wetGround", Boolean.toString(wetGround));
        properties.setProperty("sunRays", Boolean.toString(sunRays));
        properties.setProperty("playerAnimation", Boolean.toString(playerAnimation));
        properties.setProperty("noAttackCooldown", Boolean.toString(noAttackCooldown));
        properties.setProperty("effectDensity", Integer.toString(effectDensity));
        properties.setProperty("wetGroundStrength", Integer.toString(wetGroundStrength));
        properties.setProperty("sunRayStrength", Integer.toString(sunRayStrength));
        properties.setProperty("particleSpeed", Integer.toString(particleSpeed));
        properties.setProperty("wettingSeconds", Integer.toString(wettingSeconds));
        properties.setProperty("animationSpeed", Integer.toString(animationSpeed));
        try {
            Files.createDirectories(path.getParent());
            try (OutputStream output = Files.newOutputStream(path)) {
                properties.store(output, "Sheeply settings");
            }
        } catch (IOException e) {
            LOGGER.warn("Could not save Sheeply settings to {}", path, e);
        }
    }
}
