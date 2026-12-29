package io.github.lazylanexd.sheeply;

import net.fabricmc.api.ModInitializer;

public final class Sheeply implements ModInitializer {
    public static final SheeplyConfig CONFIG = new SheeplyConfig();
    public static final VanillaTweaksConfig VANILLA = new VanillaTweaksConfig();

    @Override
    public void onInitialize() {
        CONFIG.load();
        VANILLA.load();
    }
}
