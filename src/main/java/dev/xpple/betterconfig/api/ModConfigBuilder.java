package dev.xpple.betterconfig.api;

import dev.xpple.betterconfig.impl.ConfigCommand;
import dev.xpple.betterconfig.impl.ModConfigImpl;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;

/**
 * Reimplementation of betterconfig's {@code ModConfigBuilder} for the NeoForge port. Building the
 * config registers it and installs a {@code cconfig} command for viewing/editing values.
 *
 * @param <C> unused component type, kept for source compatibility with betterconfig
 */
public final class ModConfigBuilder<C> {
    private final String modId;
    private final Class<?> configClass;

    public ModConfigBuilder(String modId, Class<?> configClass) {
        this.modId = modId;
        this.configClass = configClass;
    }

    public ModConfig<C> build() {
        ModConfigImpl<C> config = new ModConfigImpl<>(modId, configClass);
        BetterConfigAPI.getInstance().register(config);
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> ConfigCommand.register(dispatcher, config));
        return config;
    }
}
