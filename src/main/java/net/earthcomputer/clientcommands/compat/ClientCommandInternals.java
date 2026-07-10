package net.earthcomputer.clientcommands.compat;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.BuiltInExceptionProvider;
import com.mojang.brigadier.exceptions.CommandExceptionType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.tree.CommandNode;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.util.profiling.Profiler;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.argument;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.literal;

/**
 * Owns the client-side command dispatcher and drives execution. Reimplementation of Fabric API's
 * internal {@code ClientCommandInternals} for the NeoForge port of clientcommands, so that the
 * mod's ~85 command files and the vendored clientarguments compile and run unchanged.
 */
public final class ClientCommandInternals {
    private static final Logger LOGGER = LoggerFactory.getLogger("clientcommands-compat");
    private static final String API_COMMAND_NAME = "clientcommands-compat:client";
    private static final String SHORT_API_COMMAND_NAME = "ccc";

    @Nullable
    private static CommandDispatcher<FabricClientCommandSource> activeDispatcher;

    private ClientCommandInternals() {
    }

    public static void setActiveDispatcher(@Nullable CommandDispatcher<FabricClientCommandSource> dispatcher) {
        activeDispatcher = dispatcher;
    }

    @Nullable
    public static CommandDispatcher<FabricClientCommandSource> getActiveDispatcher() {
        return activeDispatcher;
    }

    /**
     * (Re)builds the client command dispatcher and fires the registration callback. Called from the
     * ClientPacketListener login hook.
     */
    public static void rebuildDispatcher(CommandBuildContext buildContext) {
        CommandDispatcher<FabricClientCommandSource> dispatcher = new CommandDispatcher<>();
        setActiveDispatcher(dispatcher);
        ClientCommandRegistrationCallback.EVENT.invoker().register(dispatcher, buildContext);
        finalizeInit();
    }

    /**
     * Executes a command against the client dispatcher.
     *
     * @return {@code true} if the command was handled client-side and should not be sent to the server.
     */
    public static boolean executeCommand(String command) {
        if (activeDispatcher == null) {
            return false;
        }

        Minecraft client = Minecraft.getInstance();
        if (client.getConnection() == null) {
            return false;
        }

        FabricClientCommandSource commandSource = (FabricClientCommandSource) client.getConnection().getSuggestionsProvider();

        Profiler.get().push(command);

        try {
            activeDispatcher.execute(command, commandSource);
            return true;
        } catch (CommandSyntaxException e) {
            boolean ignored = isIgnoredException(e.getType());

            if (ignored) {
                LOGGER.debug("Syntax exception for client-sided command '{}'", command, e);
                return false;
            }

            LOGGER.warn("Syntax exception for client-sided command '{}'", command, e);
            commandSource.sendError(getErrorMessage(e));
            return true;
        } catch (Exception e) {
            LOGGER.warn("Error while executing client-sided command '{}'", command, e);
            commandSource.sendError(Component.nullToEmpty(e.getMessage()));
            return true;
        } finally {
            Profiler.get().pop();
        }
    }

    private static boolean isIgnoredException(CommandExceptionType type) {
        BuiltInExceptionProvider builtins = CommandSyntaxException.BUILT_IN_EXCEPTIONS;
        return type == builtins.dispatcherUnknownCommand() || type == builtins.dispatcherParseException();
    }

    private static Component getErrorMessage(CommandSyntaxException e) {
        Component message = ComponentUtils.fromMessage(e.getRawMessage());
        String context = e.getContext();
        return context != null ? Component.translatable("command.context.parse_error", message, e.getCursor(), context) : message;
    }

    public static void finalizeInit() {
        if (activeDispatcher == null) {
            return;
        }

        if (!activeDispatcher.getRoot().getChildren().isEmpty()) {
            LiteralArgumentBuilder<FabricClientCommandSource> help = literal("help");
            help.executes(ClientCommandInternals::executeRootHelp);
            help.then(argument("command", StringArgumentType.greedyString()).executes(ClientCommandInternals::executeArgumentHelp));

            CommandNode<FabricClientCommandSource> mainNode = activeDispatcher.register(literal(API_COMMAND_NAME).then(help));
            activeDispatcher.register(literal(SHORT_API_COMMAND_NAME).redirect(mainNode));
        }

        // findAmbiguities is only a developer diagnostic; it walks the tree parsing argument
        // examples, which can throw. It must never crash the login packet handler.
        try {
            activeDispatcher.findAmbiguities((parent, child, sibling, inputs) ->
                LOGGER.debug("Ambiguity between arguments {} and {} with inputs: {}", activeDispatcher.getPath(child), activeDispatcher.getPath(sibling), inputs));
        } catch (Exception e) {
            LOGGER.warn("Error while checking for command ambiguities", e);
        }
    }

    private static int executeRootHelp(CommandContext<FabricClientCommandSource> context) {
        context.getSource().sendFeedback(Component.literal("Client commands are provided by clientcommands."));
        return 0;
    }

    private static int executeArgumentHelp(CommandContext<FabricClientCommandSource> context) {
        return 0;
    }

    /**
     * Copies the client command tree into {@code target} (the vanilla server command dispatcher) so
     * that clientcommands' commands appear in the command suggestion UI.
     */
    public static void addCommands(CommandDispatcher<FabricClientCommandSource> target, FabricClientCommandSource source) {
        if (activeDispatcher == null) {
            return;
        }
        Map<CommandNode<FabricClientCommandSource>, CommandNode<FabricClientCommandSource>> originalToCopy = new HashMap<>();
        originalToCopy.put(activeDispatcher.getRoot(), target.getRoot());
        copyChildren(activeDispatcher.getRoot(), target.getRoot(), source, originalToCopy);
    }

    private static void copyChildren(
            CommandNode<FabricClientCommandSource> origin,
            CommandNode<FabricClientCommandSource> target,
            FabricClientCommandSource source,
            Map<CommandNode<FabricClientCommandSource>, CommandNode<FabricClientCommandSource>> originalToCopy
    ) {
        for (CommandNode<FabricClientCommandSource> child : origin.getChildren()) {
            if (!child.canUse(source)) {
                continue;
            }

            ArgumentBuilder<FabricClientCommandSource, ?> builder = child.createBuilder();

            builder.requires(s -> true); // already checked above

            if (builder.getCommand() != null) {
                builder.executes(context -> 0);
            }

            if (builder.getRedirect() != null) {
                builder.redirect(originalToCopy.get(builder.getRedirect()));
            }

            CommandNode<FabricClientCommandSource> result = builder.build();
            originalToCopy.put(child, result);
            target.addChild(result);

            if (!child.getChildren().isEmpty()) {
                copyChildren(child, result, source, originalToCopy);
            }
        }
    }
}
