// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.commands;

import com.mojang.brigadier.Message;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.ParseResults;
import java.util.Iterator;
import java.util.Map;
import com.google.common.collect.Iterables;
import com.mojang.brigadier.context.ParsedCommandNode;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.network.chat.Component;
import com.mojang.brigadier.tree.CommandNode;
import net.minecraft.commands.Commands;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;

public class HelpCommand
{
    private static final SimpleCommandExceptionType ERROR_FAILED;
    
    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register((LiteralArgumentBuilder<CommandSourceStack>)Commands.literal("help").executes(context -> {
            final Map<CommandNode<CommandSourceStack>, String> smartUsage = dispatcher.getSmartUsage(dispatcher.getRoot(), context.getSource());
            smartUsage.values().iterator();
            final Iterator iterator;
            while (iterator.hasNext()) {
                final String string = iterator.next();
                context.getSource().sendSuccess(() -> Component.literal("/" + string), false);
            }
            return smartUsage.size();
        }).then(Commands.argument("command", (ArgumentType<Object>)StringArgumentType.greedyString()).executes(context -> {
            final ParseResults<CommandSourceStack> parseResults = dispatcher.parse(StringArgumentType.getString(context, "command"), context.getSource());
            if (parseResults.getContext().getNodes().isEmpty()) {
                throw HelpCommand.ERROR_FAILED.create();
            }
            else {
                final Map<CommandNode<CommandSourceStack>, String> smartUsage2 = dispatcher.getSmartUsage(Iterables.getLast(parseResults.getContext().getNodes()).getNode(), context.getSource());
                smartUsage2.values().iterator();
                final Iterator iterator2;
                while (iterator2.hasNext()) {
                    final String string2 = iterator2.next();
                    context.getSource().sendSuccess(() -> Component.literal("/" + parseResults.getReader().getString() + " " + string), false);
                }
                return smartUsage2.size();
            }
        })));
    }
    
    static {
        ERROR_FAILED = new SimpleCommandExceptionType(Component.translatable("commands.help.failed"));
    }
}
