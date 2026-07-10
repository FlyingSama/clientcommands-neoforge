package net.fabricmc.fabric.api.itemgroup.v1;

import net.minecraft.world.item.CreativeModeTab;

/**
 * Shim of Fabric API's {@code FabricItemGroup}. On NeoForge, vanilla's {@code CreativeModeTab.builder()}
 * already provides the standalone builder Fabric exposed, so this simply delegates.
 */
public final class FabricItemGroup {
    private FabricItemGroup() {
    }

    public static CreativeModeTab.Builder builder() {
        return CreativeModeTab.builder(CreativeModeTab.Row.TOP, 0);
    }
}
