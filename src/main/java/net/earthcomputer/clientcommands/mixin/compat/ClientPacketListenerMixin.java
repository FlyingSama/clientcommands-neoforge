package net.earthcomputer.clientcommands.mixin.compat;

import com.mojang.brigadier.CommandDispatcher;
import net.earthcomputer.clientcommands.compat.ClientCommandInternals;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientSuggestionProvider;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.protocol.game.ClientboundCommandsPacket;
import net.minecraft.network.protocol.game.ClientboundLoginPacket;
import net.minecraft.world.flag.FeatureFlagSet;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Client command input hook. Reimplementation of Fabric API's client command dispatcher lifecycle
 * for the NeoForge port:
 * <ul>
 *   <li>on login, (re)builds the client command dispatcher and fires the registration callback;</li>
 *   <li>on receiving the server command tree, merges client commands in for suggestions;</li>
 *   <li>intercepts command sending to execute client-side commands instead of forwarding them.</li>
 * </ul>
 */
@Mixin(net.minecraft.client.multiplayer.ClientPacketListener.class)
public abstract class ClientPacketListenerMixin {
    @Shadow
    private CommandDispatcher<ClientSuggestionProvider> commands;

    @Shadow
    @Final
    private ClientSuggestionProvider suggestionsProvider;

    @Shadow
    @Final
    private FeatureFlagSet enabledFeatures;

    @Shadow
    @Final
    private RegistryAccess.Frozen registryAccess;

    @Inject(method = "handleLogin", at = @At("RETURN"))
    private void clientcommands$onGameJoin(ClientboundLoginPacket packet, CallbackInfo info) {
        ClientCommandInternals.rebuildDispatcher(CommandBuildContext.simple(this.registryAccess, this.enabledFeatures));
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    @Inject(method = "handleCommands", at = @At("RETURN"))
    private void clientcommands$onCommandTree(ClientboundCommandsPacket packet, CallbackInfo info) {
        ClientCommandInternals.addCommands((CommandDispatcher) this.commands, (FabricClientCommandSource) this.suggestionsProvider);
    }

    @Inject(method = "sendCommand", at = @At("HEAD"), cancellable = true)
    private void clientcommands$onSendCommand(String command, CallbackInfo info) {
        if (ClientCommandInternals.executeCommand(command)) {
            info.cancel();
        }
    }

    @Inject(method = "sendUnattendedCommand", at = @At("HEAD"), cancellable = true, require = 0)
    private void clientcommands$onSendUnattendedCommand(String command, Screen screen, CallbackInfo info) {
        if (ClientCommandInternals.executeCommand(command)) {
            info.cancel();
        }
    }
}
