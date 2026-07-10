package dev.xpple.betterconfig.api;

import dev.xpple.betterconfig.impl.ModConfigImpl;

import java.util.HashMap;
import java.util.Map;

/**
 * Reimplementation of betterconfig's {@code BetterConfigAPI} for the NeoForge port. Holds the
 * registry of mod configs keyed by mod id.
 */
public final class BetterConfigAPI {
    private static final BetterConfigAPI INSTANCE = new BetterConfigAPI();

    private final Map<String, ModConfigImpl<?>> configs = new HashMap<>();

    private BetterConfigAPI() {
    }

    public static BetterConfigAPI getInstance() {
        return INSTANCE;
    }

    @SuppressWarnings("unchecked")
    public <C> ModConfig<C> getModConfig(String modId) {
        return (ModConfig<C>) configs.get(modId);
    }

    public ModConfigImpl<?> getModConfigImpl(String modId) {
        return configs.get(modId);
    }

    public void register(ModConfigImpl<?> config) {
        configs.put(config.getModId(), config);
    }
}
