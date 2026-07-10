package dev.xpple.simplewaypoints;

import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Path;

/**
 * Stub of SimpleWaypoints for the NeoForge port of clientcommands. Waypoints are not yet
 * reimplemented; this provides the config path used by clientcommands' waypoint migration so it
 * compiles and degrades gracefully.
 */
public final class SimpleWaypoints {
    private SimpleWaypoints() {
    }

    public static final Path MOD_CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("simplewaypoints");
}
