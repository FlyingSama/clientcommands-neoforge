package net.earthcomputer.clientcommands;

import net.earthcomputer.clientcommands.command.CreativeTabCommand;
import net.earthcomputer.clientcommands.features.CommandExecutionCustomPayload;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.Registries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import net.neoforged.neoforge.registries.RegisterEvent;

/**
 * NeoForge entry point for clientcommands. Bridges NeoForge's mod/game event buses onto the Fabric-style
 * lifecycle the ported code expects:
 * <ul>
 *   <li>runs {@link ClientCommands#onInitializeClient()} during client setup;</li>
 *   <li>registers the optional command-execution payload;</li>
 *   <li>fires {@link ClientTickEvents#START_CLIENT_TICK} each client tick.</li>
 * </ul>
 * Client command registration and the command input hook live in the compat mixins on
 * {@code ClientPacketListener}.
 */
@Mod("clientcommands")
public final class ClientCommandsMod {
    public ClientCommandsMod(IEventBus modEventBus) {
        modEventBus.addListener(this::onClientSetup);
        modEventBus.addListener(this::onRegisterPayloads);
        modEventBus.addListener(this::onRegister);
        NeoForge.EVENT_BUS.addListener(this::onClientTick);
    }

    private void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> new ClientCommands().onInitializeClient());
    }

    private void onRegister(RegisterEvent event) {
        // Register user-defined creative tabs during the registration phase (before the registry freezes).
        if (event.getRegistryKey().equals(Registries.CREATIVE_MODE_TAB)) {
            CreativeTabCommand.registerCreativeTabs(event);
        }
    }

    private void onRegisterPayloads(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("clientcommands").optional();
        // Client -> server echo of executed clientcommands commands. The server usually ignores it.
        registrar.playToServer(CommandExecutionCustomPayload.TYPE, CommandExecutionCustomPayload.CODEC, (payload, context) -> {
        });
    }

    private void onClientTick(ClientTickEvent.Pre event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft != null) {
            ClientTickEvents.START_CLIENT_TICK.invoker().onStartTick(minecraft);
        }
    }
}
