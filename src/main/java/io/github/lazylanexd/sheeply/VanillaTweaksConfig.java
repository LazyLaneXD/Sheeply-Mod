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

public final class VanillaTweaksConfig {
    private static final Logger LOGGER = LogManager.getLogger("Sheeply");
    private final Path path = FabricLoader.getInstance().getConfigDir().resolve("sheeply-vanilla.properties");
    public boolean adaptiveEyes = true;
    public int eyeAdjustmentPercent = 20;
    public boolean smartOutline = true;
    public boolean smoothThirdPersonCamera = true;
    public boolean soundDucking = true;
    public int soundDuckingPercent = 30;
    public boolean fastLadderSlide = true;
    public boolean reachAroundPlacement = true;
    public boolean itemFireBuffer = true;
    public int itemFireBufferTicks = 60;
    public boolean miningPickupAssist = true;
    public boolean miningDropClumping = true;
    public boolean mountedHorseSwimming = true;
    public boolean smootherBoatTurning = true;
    public boolean fasterPoweredMinecarts = true;
    public int poweredMinecartSpeedPercent = 150;

    public void load() {
        Properties properties = new Properties();
        if (Files.isRegularFile(path)) {
            try (InputStream input = Files.newInputStream(path)) {
                properties.load(input);
            } catch (IOException | IllegalArgumentException e) {
                LOGGER.warn("Could not read Sheeply vanilla settings from {}", path, e);
                return;
            }
        }
        adaptiveEyes = readBoolean(properties, "adaptiveEyes", adaptiveEyes);
        eyeAdjustmentPercent = readInt(properties, "eyeAdjustmentPercent", eyeAdjustmentPercent, 0, 30);
        smartOutline = readBoolean(properties, "smartOutline", smartOutline);
        smoothThirdPersonCamera = readBoolean(properties, "smoothThirdPersonCamera", smoothThirdPersonCamera);
        soundDucking = readBoolean(properties, "soundDucking", soundDucking);
        soundDuckingPercent = readInt(properties, "soundDuckingPercent", soundDuckingPercent, 0, 50);
        fastLadderSlide = readBoolean(properties, "fastLadderSlide", fastLadderSlide);
        reachAroundPlacement = readBoolean(properties, "reachAroundPlacement", reachAroundPlacement);
        itemFireBuffer = readBoolean(properties, "itemFireBuffer", itemFireBuffer);
        itemFireBufferTicks = readInt(properties, "itemFireBufferTicks", itemFireBufferTicks, 0, 200);
        miningPickupAssist = readBoolean(properties, "miningPickupAssist", miningPickupAssist);
        miningDropClumping = readBoolean(properties, "miningDropClumping", miningDropClumping);
        mountedHorseSwimming = readBoolean(properties, "mountedHorseSwimming", mountedHorseSwimming);
        smootherBoatTurning = readBoolean(properties, "smootherBoatTurning", smootherBoatTurning);
        fasterPoweredMinecarts = readBoolean(properties, "fasterPoweredMinecarts", fasterPoweredMinecarts);
        poweredMinecartSpeedPercent = readInt(properties, "poweredMinecartSpeedPercent", poweredMinecartSpeedPercent, 100, 200);
        if (!Files.exists(path)) {
            properties.setProperty("adaptiveEyes", Boolean.toString(adaptiveEyes));
            properties.setProperty("eyeAdjustmentPercent", Integer.toString(eyeAdjustmentPercent));
            properties.setProperty("smartOutline", Boolean.toString(smartOutline));
            properties.setProperty("smoothThirdPersonCamera", Boolean.toString(smoothThirdPersonCamera));
            properties.setProperty("soundDucking", Boolean.toString(soundDucking));
            properties.setProperty("soundDuckingPercent", Integer.toString(soundDuckingPercent));
            properties.setProperty("fastLadderSlide", Boolean.toString(fastLadderSlide));
            properties.setProperty("reachAroundPlacement", Boolean.toString(reachAroundPlacement));
            properties.setProperty("itemFireBuffer", Boolean.toString(itemFireBuffer));
            properties.setProperty("itemFireBufferTicks", Integer.toString(itemFireBufferTicks));
            properties.setProperty("miningPickupAssist", Boolean.toString(miningPickupAssist));
            properties.setProperty("miningDropClumping", Boolean.toString(miningDropClumping));
            properties.setProperty("mountedHorseSwimming", Boolean.toString(mountedHorseSwimming));
            properties.setProperty("smootherBoatTurning", Boolean.toString(smootherBoatTurning));
            properties.setProperty("fasterPoweredMinecarts", Boolean.toString(fasterPoweredMinecarts));
            properties.setProperty("poweredMinecartSpeedPercent", Integer.toString(poweredMinecartSpeedPercent));
            try {
                Files.createDirectories(path.getParent());
                try (OutputStream output = Files.newOutputStream(path)) {
                    properties.store(output, "Sheeply vanilla tweaks");
                }
            } catch (IOException e) {
                LOGGER.warn("Could not save Sheeply vanilla settings to {}", path, e);
            }
        }
    }

    private boolean readBoolean(Properties properties, String key, boolean fallback) {
        String value = properties.getProperty(key);
        if (value == null) {
            return fallback;
        }
        if ("true".equalsIgnoreCase(value) || "false".equalsIgnoreCase(value)) {
            return Boolean.parseBoolean(value);
        }
        LOGGER.warn("Invalid Sheeply vanilla setting {}; using {}", key, fallback);
        return fallback;
    }

    private int readInt(Properties properties, String key, int fallback, int min, int max) {
        String value = properties.getProperty(key);
        if (value == null) {
            return fallback;
        }
        try {
            return Math.max(min, Math.min(max, Integer.parseInt(value)));
        } catch (NumberFormatException e) {
            LOGGER.warn("Invalid Sheeply vanilla setting {}; using {}", key, fallback);
            return fallback;
        }
    }
}
