package dev.xpple.simplewaypoints.api;

import com.mojang.logging.LogUtils;
import org.slf4j.Logger;

/**
 * Stub of SimpleWaypoints' API for the NeoForge port. Waypoint rendering and the {@code cwaypoint}
 * command alias are not yet reimplemented; calls are recorded but otherwise no-ops.
 */
public final class SimpleWaypointsAPI {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final SimpleWaypointsAPI INSTANCE = new SimpleWaypointsAPI();

    private SimpleWaypointsAPI() {
    }

    public static SimpleWaypointsAPI getInstance() {
        return INSTANCE;
    }

    public void registerCommandAlias(String alias) {
        LOGGER.info("SimpleWaypoints stub: command alias '{}' requested but waypoints are not yet ported to NeoForge", alias);
    }
}
