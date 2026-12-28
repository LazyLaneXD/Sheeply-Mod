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
    public volatile boolean noAttackCooldown = true;
    public int effectDensity = 3;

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
            noAttackCooldown = readBoolean(properties, "noAttackCooldown", noAttackCooldown);
            try {
                effectDensity = Math.max(1, Math.min(5,
                    Integer.parseInt(properties.getProperty("effectDensity", "3"))));
            } catch (NumberFormatException e) {
                LOGGER.warn("Invalid Sheeply effect density; using the default");
            }
        } catch (IOException | IllegalArgumentException e) {
            LOGGER.warn("Could not read Sheeply settings from {}", path, e);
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
        properties.setProperty("noAttackCooldown", Boolean.toString(noAttackCooldown));
        properties.setProperty("effectDensity", Integer.toString(effectDensity));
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
