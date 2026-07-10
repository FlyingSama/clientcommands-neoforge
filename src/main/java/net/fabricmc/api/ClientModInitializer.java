package net.fabricmc.api;

/**
 * Shim of Fabric's {@code ClientModInitializer} entry-point interface. On NeoForge the mod is
 * bootstrapped by {@link net.earthcomputer.clientcommands.ClientCommandsMod}, which invokes
 * {@link #onInitializeClient()}.
 */
public interface ClientModInitializer {
    void onInitializeClient();
}
