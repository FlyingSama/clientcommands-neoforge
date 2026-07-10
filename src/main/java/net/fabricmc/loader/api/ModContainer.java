package net.fabricmc.loader.api;

import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Path;
import java.util.Optional;

/**
 * Shim of Fabric Loader's {@code ModContainer}, wrapping a NeoForge {@code ModContainer}. Only
 * {@link #findPath(String)} is used by clientcommands (to read the embedded build_info.json).
 *
 * <p>The lookup goes through the class loader, which resolves to a real filesystem path in the dev
 * environment (exploded resources). In production the jar URL cannot be turned into a {@link Path}
 * directly, so this returns empty and {@code BuildInfo} falls back to "unknown".
 */
public final class ModContainer {
    private final net.neoforged.fml.ModContainer delegate;

    ModContainer(net.neoforged.fml.ModContainer delegate) {
        this.delegate = delegate;
    }

    public Optional<Path> findPath(String file) {
        URL url = ModContainer.class.getClassLoader().getResource(file);
        if (url == null) {
            return Optional.empty();
        }
        try {
            return Optional.of(Path.of(url.toURI()));
        } catch (URISyntaxException | RuntimeException e) {
            return Optional.empty();
        }
    }
}
