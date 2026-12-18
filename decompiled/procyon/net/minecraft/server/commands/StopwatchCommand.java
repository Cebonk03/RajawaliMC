// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.commands;

import com.mojang.brigadier.Message;
import net.minecraft.commands.SharedSuggestionProvider;
import java.util.concurrent.CompletableFuture;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.server.MinecraftServer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Stopwatch;
import net.minecraft.world.Stopwatches;
import net.minecraft.resources.Identifier;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.arguments.ArgumentType;
import net.minecraft.commands.arguments.IdentifierArgument;
import java.util.function.Predicate;
import net.minecraft.commands.Commands;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;

public class StopwatchCommand
{
    private static final DynamicCommandExceptionType ERROR_ALREADY_EXISTS;
    public static final DynamicCommandExceptionType ERROR_DOES_NOT_EXIST;
    public static final SuggestionProvider<CommandSourceStack> SUGGEST_STOPWATCHES;
    
    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register((LiteralArgumentBuilder<CommandSourceStack>)Commands.literal("stopwatch").requires((Predicate<CommandSourceStack>)Commands.hasPermission(Commands.LEVEL_GAMEMASTERS)).then(Commands.literal("create").then(Commands.argument("id", (ArgumentType<Object>)IdentifierArgument.id()).executes(context -> createStopwatch(context.getSource(), IdentifierArgument.getId(context, "id"))))).then(Commands.literal("query").then((ArgumentBuilder<CommandSourceStack, ?>)Commands.argument("id", (ArgumentType<Object>)IdentifierArgument.id()).suggests(StopwatchCommand.SUGGEST_STOPWATCHES).then(Commands.argument("scale", (ArgumentType<Object>)DoubleArgumentType.doubleArg()).executes(context -> queryStopwatch(context.getSource(), IdentifierArgument.getId(context, "id"), DoubleArgumentType.getDouble(context, "scale")))).executes(context -> queryStopwatch(context.getSource(), IdentifierArgument.getId(context, "id"), 1.0)))).then(Commands.literal("restart").then(Commands.argument("id", (ArgumentType<Object>)IdentifierArgument.id()).suggests(StopwatchCommand.SUGGEST_STOPWATCHES).executes(context -> restartStopwatch(context.getSource(), IdentifierArgument.getId(context, "id"))))).then(Commands.literal("remove").then(Commands.argument("id", (ArgumentType<Object>)IdentifierArgument.id()).suggests(StopwatchCommand.SUGGEST_STOPWATCHES).executes(context -> removeStopwatch(context.getSource(), IdentifierArgument.getId(context, "id"))))));
    }
    
    private static int createStopwatch(final CommandSourceStack source, final Identifier id) throws CommandSyntaxException {
        final MinecraftServer server = source.getServer();
        final Stopwatches stopwatches = server.getStopwatches();
        final Stopwatch stopwatch = new Stopwatch(Stopwatches.currentTime());
        if (!stopwatches.add(id, stopwatch)) {
            throw StopwatchCommand.ERROR_ALREADY_EXISTS.create(id);
        }
        source.sendSuccess(() -> Component.translatable("commands.stopwatch.create.success", Component.translationArg(id)), true);
        return 1;
    }
    
    private static int queryStopwatch(final CommandSourceStack source, final Identifier id, final double scale) throws CommandSyntaxException {
        final MinecraftServer server = source.getServer();
        final Stopwatches stopwatches = server.getStopwatches();
        final Stopwatch stopwatch = stopwatches.get(id);
        if (stopwatch == null) {
            throw StopwatchCommand.ERROR_DOES_NOT_EXIST.create(id);
        }
        final long l = Stopwatches.currentTime();
        final double d = stopwatch.elapsedSeconds(l);
        source.sendSuccess(() -> Component.translatable("commands.stopwatch.query", Component.translationArg(id), d), true);
        return (int)(d * scale);
    }
    
    private static int restartStopwatch(final CommandSourceStack source, final Identifier id) throws CommandSyntaxException {
        final MinecraftServer server = source.getServer();
        final Stopwatches stopwatches = server.getStopwatches();
        if (!stopwatches.update(id, stopwatch -> new Stopwatch(Stopwatches.currentTime()))) {
            throw StopwatchCommand.ERROR_DOES_NOT_EXIST.create(id);
        }
        source.sendSuccess(() -> Component.translatable("commands.stopwatch.restart.success", Component.translationArg(id)), true);
        return 1;
    }
    
    private static int removeStopwatch(final CommandSourceStack source, final Identifier id) throws CommandSyntaxException {
        final MinecraftServer server = source.getServer();
        final Stopwatches stopwatches = server.getStopwatches();
        if (!stopwatches.remove(id)) {
            throw StopwatchCommand.ERROR_DOES_NOT_EXIST.create(id);
        }
        source.sendSuccess(() -> Component.translatable("commands.stopwatch.remove.success", Component.translationArg(id)), true);
        return 1;
    }
    
    static {
        ERROR_ALREADY_EXISTS = new DynamicCommandExceptionType(object -> Component.translatableEscape("commands.stopwatch.already_exists", object));
        ERROR_DOES_NOT_EXIST = new DynamicCommandExceptionType(object -> Component.translatableEscape("commands.stopwatch.does_not_exist", object));
        SUGGEST_STOPWATCHES = ((context, suggestionsBuilder) -> SharedSuggestionProvider.suggestResource(context.getSource().getServer().getStopwatches().ids(), suggestionsBuilder));
    }
}
