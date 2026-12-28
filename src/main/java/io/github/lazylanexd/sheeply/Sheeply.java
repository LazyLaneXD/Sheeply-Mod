package io.github.lazylanexd.sheeply;

import net.fabricmc.api.ModInitializer;

public final class Sheeply implements ModInitializer {
    public static final SheeplyConfig CONFIG = new SheeplyConfig();

    @Override
    public void onInitialize() {
        CONFIG.load();
    }
}
