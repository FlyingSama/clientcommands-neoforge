package net.fabricmc.fabric.api.client.command.v2;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;

/**
 * Extensions to {@link SharedSuggestionProvider} for client-sided commands. Reimplemented for the
 * NeoForge port of clientcommands to match the Fabric API interface clientcommands and the vendored
 * clientarguments were written against (fabric-api 0.139.4+1.21.11).
 *
 * <p>Implemented via mixin onto {@code net.minecraft.client.multiplayer.ClientSuggestionProvider}.
 */
public interface FabricClientCommandSource extends SharedSuggestionProvider {
    void sendFeedback(Component message);

    void sendError(Component message);

    Minecraft getClient();

    LocalPlayer getPlayer();

    default Entity getEntity() {
        return getPlayer();
    }

    default Vec3 getPosition() {
        return getPlayer().position();
    }

    default Vec2 getRotation() {
        return getPlayer().getRotationVector();
    }

    ClientLevel getWorld();

    default Object getMeta(String key) {
        return null;
    }
}
