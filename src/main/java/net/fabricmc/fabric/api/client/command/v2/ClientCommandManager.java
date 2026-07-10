package net.fabricmc.fabric.api.client.command.v2;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import net.earthcomputer.clientcommands.compat.ClientCommandInternals;
import org.jetbrains.annotations.Nullable;

/**
 * Reimplementation of Fabric API's {@code ClientCommandManager} for the NeoForge port. Backed by
 * {@link ClientCommandInternals}, which owns the client command dispatcher and execution.
 */
public final class ClientCommandManager {
    private ClientCommandManager() {
    }

    @Nullable
    public static CommandDispatcher<FabricClientCommandSource> getActiveDispatcher() {
        return ClientCommandInternals.getActiveDispatcher();
    }

    public static LiteralArgumentBuilder<FabricClientCommandSource> literal(String name) {
        return LiteralArgumentBuilder.literal(name);
    }

    public static <T> RequiredArgumentBuilder<FabricClientCommandSource, T> argument(String name, ArgumentType<T> type) {
        return RequiredArgumentBuilder.argument(name, type);
    }
}
