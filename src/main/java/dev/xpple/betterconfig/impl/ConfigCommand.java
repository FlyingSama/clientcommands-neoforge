package dev.xpple.betterconfig.impl;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.LongArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.network.chat.Component;

import java.lang.reflect.Field;
import java.util.Locale;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.literal;

/**
 * Reimplementation of betterconfig's client config command. Mirrors the real syntax
 * {@code /cconfig <mod id> <config> get|set <value>|reset}.
 */
public final class ConfigCommand {
    private ConfigCommand() {
    }

    public static void register(CommandDispatcher<FabricClientCommandSource> dispatcher, ModConfigImpl<?> config) {
        LiteralArgumentBuilder<FabricClientCommandSource> modBranch = literal(config.getModId());

        for (String name : config.getConfigNames()) {
            Field field = config.getField(name);
            LiteralArgumentBuilder<FabricClientCommandSource> configBranch = literal(name)
                .executes(ctx -> get(ctx.getSource(), config, name));

            configBranch.then(literal("get").executes(ctx -> get(ctx.getSource(), config, name)));

            if (!config.isReadOnly(name)) {
                configBranch.then(literal("reset").executes(ctx -> reset(ctx.getSource(), config, name)));
                configBranch.then(literal("set").then(valueArgument(field, config, name)));
            }

            modBranch.then(configBranch);
        }

        dispatcher.register(literal("cconfig").then(modBranch));
    }

    private static RequiredArgumentBuilder<FabricClientCommandSource, ?> valueArgument(Field field, ModConfigImpl<?> config, String name) {
        Class<?> type = field.getType();
        if (type == boolean.class || type == Boolean.class) {
            return RequiredArgumentBuilder.<FabricClientCommandSource, Boolean>argument("value", BoolArgumentType.bool())
                .executes(ctx -> set(ctx.getSource(), config, name, BoolArgumentType.getBool(ctx, "value")));
        }
        if (type == int.class || type == Integer.class) {
            return RequiredArgumentBuilder.<FabricClientCommandSource, Integer>argument("value", IntegerArgumentType.integer())
                .executes(ctx -> set(ctx.getSource(), config, name, IntegerArgumentType.getInteger(ctx, "value")));
        }
        if (type == long.class || type == Long.class) {
            return RequiredArgumentBuilder.<FabricClientCommandSource, Long>argument("value", LongArgumentType.longArg())
                .executes(ctx -> set(ctx.getSource(), config, name, LongArgumentType.getLong(ctx, "value")));
        }
        if (type == float.class || type == Float.class) {
            return RequiredArgumentBuilder.<FabricClientCommandSource, Float>argument("value", FloatArgumentType.floatArg())
                .executes(ctx -> set(ctx.getSource(), config, name, FloatArgumentType.getFloat(ctx, "value")));
        }
        if (type == double.class || type == Double.class) {
            return RequiredArgumentBuilder.<FabricClientCommandSource, Double>argument("value", DoubleArgumentType.doubleArg())
                .executes(ctx -> set(ctx.getSource(), config, name, DoubleArgumentType.getDouble(ctx, "value")));
        }
        if (type.isEnum()) {
            return RequiredArgumentBuilder.<FabricClientCommandSource, String>argument("value", StringArgumentType.word())
                .suggests((ctx, builder) -> {
                    String remaining = builder.getRemainingLowerCase();
                    for (Object constant : type.getEnumConstants()) {
                        String cn = ((Enum<?>) constant).name();
                        if (cn.toLowerCase(Locale.ROOT).startsWith(remaining)) {
                            builder.suggest(cn);
                        }
                    }
                    return builder.buildFuture();
                })
                .executes(ctx -> setParsed(ctx, config, name, field, StringArgumentType.getString(ctx, "value")));
        }
        // String and everything else: greedy string
        return RequiredArgumentBuilder.<FabricClientCommandSource, String>argument("value", StringArgumentType.greedyString())
            .executes(ctx -> setParsed(ctx, config, name, field, StringArgumentType.getString(ctx, "value")));
    }

    private static int get(FabricClientCommandSource source, ModConfigImpl<?> config, String name) {
        source.sendFeedback(Component.literal(name + " = " + config.get(name)));
        return 1;
    }

    private static int reset(FabricClientCommandSource source, ModConfigImpl<?> config, String name) {
        config.reset(name);
        source.sendFeedback(Component.literal(name + " reset to " + config.get(name)));
        return 1;
    }

    private static int set(FabricClientCommandSource source, ModConfigImpl<?> config, String name, Object value) {
        config.set(name, value);
        source.sendFeedback(Component.literal(name + " = " + config.get(name)));
        return 1;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static int setParsed(CommandContext<FabricClientCommandSource> ctx, ModConfigImpl<?> config, String name, Field field, String raw) {
        Object parsed;
        try {
            Class<?> type = field.getType();
            if (type.isEnum()) {
                parsed = Enum.valueOf((Class<? extends Enum>) type, raw.trim().toUpperCase(Locale.ROOT));
            } else {
                parsed = raw;
            }
        } catch (RuntimeException e) {
            ctx.getSource().sendError(Component.literal("Invalid value for " + name + ": " + raw));
            return 0;
        }
        return set(ctx.getSource(), config, name, parsed);
    }
}
