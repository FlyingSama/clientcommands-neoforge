package net.fabricmc.fabric.api.command.v2;

import net.minecraft.resources.Identifier;

/**
 * Shim of Fabric API's {@code FabricEntitySelectorReader} for the NeoForge port. The vendored
 * clientarguments {@code CEntitySelectorParser} implements this interface. clientcommands does not
 * use the custom-flag mechanism, so the default methods are never invoked.
 */
public interface FabricEntitySelectorReader {
    default void setCustomFlag(Identifier key, boolean value) {
        throw new UnsupportedOperationException("clientcommands port does not implement custom selector flags");
    }

    default boolean getCustomFlag(Identifier key) {
        throw new UnsupportedOperationException("clientcommands port does not implement custom selector flags");
    }
}
