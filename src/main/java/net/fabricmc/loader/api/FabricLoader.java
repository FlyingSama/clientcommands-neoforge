package net.fabricmc.loader.api;

import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLPaths;

import java.nio.file.Path;
import java.util.Optional;

/**
 * Shim of Fabric Loader's {@code FabricLoader} for the NeoForge port. Maps the small surface
 * clientcommands uses onto NeoForge's {@code FMLPaths}/{@code ModList}/{@code FMLLoader}.
 */
public final class FabricLoader {
    private static final FabricLoader INSTANCE = new FabricLoader();

    private FabricLoader() {
    }

    public static FabricLoader getInstance() {
        return INSTANCE;
    }

    public Path getConfigDir() {
        return FMLPaths.CONFIGDIR.get();
    }

    public Path getGameDir() {
        return FMLPaths.GAMEDIR.get();
    }

    public boolean isDevelopmentEnvironment() {
        return DEV_ENVIRONMENT;
    }

    // NeoForge/FancyModLoader's dev-environment API varies across versions; probe once reflectively.
    private static final boolean DEV_ENVIRONMENT = detectDevEnvironment();

    private static boolean detectDevEnvironment() {
        try {
            Class<?> env = Class.forName("net.neoforged.fml.loading.FMLEnvironment");
            try {
                Object result = env.getMethod("isProduction").invoke(null);
                if (result instanceof Boolean production) {
                    return !production;
                }
            } catch (NoSuchMethodException ignored) {
                // fall through
            }
            try {
                return !env.getField("production").getBoolean(null);
            } catch (NoSuchFieldException ignored) {
                // fall through
            }
        } catch (Throwable ignored) {
            // unknown environment - assume production
        }
        return false;
    }

    public boolean isModLoaded(String modId) {
        ModList modList = ModList.get();
        return modList != null && modList.isLoaded(modId);
    }

    public Optional<ModContainer> getModContainer(String modId) {
        ModList modList = ModList.get();
        if (modList == null) {
            return Optional.empty();
        }
        return modList.getModContainerById(modId).map(ModContainer::new);
    }
}
