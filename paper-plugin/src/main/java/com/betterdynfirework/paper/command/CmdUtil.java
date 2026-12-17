package com.betterdynfirework.paper.command;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.command.brigadier.argument.ArgumentTypes;
import io.papermc.paper.command.brigadier.argument.resolvers.FinePositionResolver;
import io.papermc.paper.math.FinePosition;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;

import java.util.Arrays;
import java.util.List;

/** Shared helpers for the BetterDynFirework Brigadier command trees. */
public final class CmdUtil {

    /** Permission node that gates every BetterDynFirework command (default: op). */
    public static final String PERMISSION = "betterdynfirework.use";

    private CmdUtil() {
    }

    public static boolean allowed(CommandSourceStack source) {
        return source.getSender().hasPermission(PERMISSION);
    }

    public static <T> RequiredArgumentBuilder<CommandSourceStack, T> arg(String name, ArgumentType<T> type) {
        return Commands.argument(name, type);
    }

    /** RGB colour component, 0..255. */
    public static RequiredArgumentBuilder<CommandSourceStack, Integer> rgb(String name) {
        return arg(name, IntegerArgumentType.integer(0, 255));
    }

    /** Unbounded double argument. */
    public static RequiredArgumentBuilder<CommandSourceStack, Double> dbl(String name) {
        return arg(name, DoubleArgumentType.doubleArg());
    }

    /** Positive integer argument (&gt;= 1). */
    public static RequiredArgumentBuilder<CommandSourceStack, Integer> positiveInt(String name) {
        return arg(name, IntegerArgumentType.integer(1));
    }

    public static RequiredArgumentBuilder<CommandSourceStack, Boolean> bool(String name) {
        return arg(name, BoolArgumentType.bool());
    }

    /** Position argument supporting absolute, relative (~ ~ ~) and local (^ ^ ^) coordinates. */
    public static RequiredArgumentBuilder<CommandSourceStack, FinePositionResolver> position(String name) {
        return arg(name, ArgumentTypes.finePosition());
    }

    @SafeVarargs
    public static List<ArgumentBuilder<CommandSourceStack, ?>> chain(ArgumentBuilder<CommandSourceStack, ?>... nodes) {
        return Arrays.asList(nodes);
    }

    /**
     * Chains argument builders so that {@code chain(a, b, c)} becomes {@code a -> b -> c},
     * returning the head node. The last node is expected to carry {@code .executes(...)}.
     */
    public static ArgumentBuilder<CommandSourceStack, ?> nest(List<ArgumentBuilder<CommandSourceStack, ?>> nodes) {
        for (int i = nodes.size() - 1; i > 0; i--) {
            nodes.get(i - 1).then(nodes.get(i));
        }
        return nodes.get(0);
    }

    /** Resolves a fine-position argument against the command source (handles ~ and ^). */
    public static FinePosition position(CommandContext<CommandSourceStack> ctx, String name) throws CommandSyntaxException {
        FinePositionResolver resolver = ctx.getArgument(name, FinePositionResolver.class);
        return resolver.resolve(ctx.getSource());
    }

    public static int i(CommandContext<CommandSourceStack> ctx, String name) {
        return IntegerArgumentType.getInteger(ctx, name);
    }

    public static double d(CommandContext<CommandSourceStack> ctx, String name) {
        return DoubleArgumentType.getDouble(ctx, name);
    }

    public static boolean b(CommandContext<CommandSourceStack> ctx, String name) {
        return BoolArgumentType.getBool(ctx, name);
    }

    /**
     * Source-only success feedback (never broadcast to other operators), matching the original mod.
     * Uses {@code CommandSender#sendMessage(Component)} (available on both Paper 1.21.11 and 26.4)
     * instead of {@code CommandSourceStack#sendSuccess}, which does not exist in the 1.21.11 API.
     */
    public static void success(CommandSourceStack source, String message) {
        source.getSender().sendMessage(Component.text(message));
    }

    /**
     * Success feedback for firework spawn commands ({@code /df ...}): shown only to players.
     * <p>
     * Tick functions executed through {@code /schedule} use the server console as their command
     * source, so echoing every spawn there floods the server log during a show. Console/RCON/function
     * sources stay silent; the firework itself is the feedback. Manual player commands still get
     * the original confirmation message in chat.
     */
    public static void spawnSuccess(CommandSourceStack source, String message) {
        if (source.getSender() instanceof Player) {
            source.getSender().sendMessage(Component.text(message));
        }
    }

    public static void failure(CommandSourceStack source, String message) {
        source.getSender().sendMessage(Component.text(message));
    }

    /** Formats an exception as the original "Error: ..." failure message and returns 0. */
    public static int error(CommandSourceStack source, Exception e) {
        String msg = e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage();
        failure(source, "Error: " + msg);
        return 0;
    }
}
