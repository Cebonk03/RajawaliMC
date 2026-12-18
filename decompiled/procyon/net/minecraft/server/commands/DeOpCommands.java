// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.commands;

import com.mojang.brigadier.Message;
import java.util.concurrent.CompletableFuture;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Iterator;
import net.minecraft.server.players.PlayerList;
import net.minecraft.network.chat.Component;
import net.minecraft.server.players.NameAndId;
import java.util.Collection;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.SharedSuggestionProvider;
import com.mojang.brigadier.arguments.ArgumentType;
import net.minecraft.commands.arguments.GameProfileArgument;
import java.util.function.Predicate;
import net.minecraft.commands.Commands;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;

public class DeOpCommands
{
    private static final SimpleCommandExceptionType ERROR_NOT_OP;
    
    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register((LiteralArgumentBuilder<CommandSourceStack>)Commands.literal("deop").requires((Predicate<CommandSourceStack>)Commands.hasPermission(Commands.LEVEL_ADMINS)).then(Commands.argument("targets", (ArgumentType<Object>)GameProfileArgument.gameProfile()).suggests((commandContext, suggestionsBuilder) -> SharedSuggestionProvider.suggest(commandContext.getSource().getServer().getPlayerList().getOpNames(), suggestionsBuilder)).executes(commandContext -> deopPlayers(commandContext.getSource(), GameProfileArgument.getGameProfiles(commandContext, "targets")))));
    }
    
    private static int deopPlayers(final CommandSourceStack source, final Collection<NameAndId> players) throws CommandSyntaxException {
        final PlayerList playerList = source.getServer().getPlayerList();
        int i = 0;
        for (final NameAndId nameAndId : players) {
            if (playerList.isOp(nameAndId)) {
                playerList.deop(nameAndId);
                ++i;
                source.sendSuccess(() -> Component.translatable("commands.deop.success", nameAndId.name()), true);
            }
        }
        if (i == 0) {
            throw DeOpCommands.ERROR_NOT_OP.create();
        }
        source.getServer().kickUnlistedPlayers();
        return i;
    }
    
    static {
        ERROR_NOT_OP = new SimpleCommandExceptionType(Component.translatable("commands.deop.failed"));
    }
}
