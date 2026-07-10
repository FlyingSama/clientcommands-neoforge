package dev.xpple.betterconfig.api;

/**
 * Reimplementation of betterconfig's {@code ModConfig} for the NeoForge port. Represents the managed
 * config of a mod. The type parameter mirrors betterconfig's component type and is unused here.
 */
public interface ModConfig<C> {
    /** Persists all non-temporary config values to disk. */
    void save();

    /** Resets all {@code temporary} config values back to their defaults. Called on disconnect. */
    void resetTemporaryConfigs();
}
