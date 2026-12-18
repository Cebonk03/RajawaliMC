// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.commands;

import com.mojang.brigadier.Message;
import java.util.concurrent.CompletableFuture;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Iterator;
import net.minecraft.server.players.UserBanList;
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

public class PardonCommand
{
    private static final SimpleCommandExceptionType ERROR_NOT_BANNED;
    
    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register((LiteralArgumentBuilder<CommandSourceStack>)Commands.literal("pardon").requires((Predicate<CommandSourceStack>)Commands.hasPermission(Commands.LEVEL_ADMINS)).then(Commands.argument("targets", (ArgumentType<Object>)GameProfileArgument.gameProfile()).suggests((commandContext, suggestionsBuilder) -> SharedSuggestionProvider.suggest(commandContext.getSource().getServer().getPlayerList().getBans().getUserList(), suggestionsBuilder)).executes(commandContext -> pardonPlayers(commandContext.getSource(), GameProfileArgument.getGameProfiles(commandContext, "targets")))));
    }
    
    private static int pardonPlayers(final CommandSourceStack source, final Collection<NameAndId> gameProfiles) throws CommandSyntaxException {
        final UserBanList bans = source.getServer().getPlayerList().getBans();
        int i = 0;
        for (final NameAndId nameAndId : gameProfiles) {
            if (bans.isBanned(nameAndId)) {
                bans.remove(nameAndId);
                ++i;
                source.sendSuccess(() -> Component.translatable("commands.pardon.success", Component.literal(nameAndId.name())), true);
            }
        }
        if (i == 0) {
            throw PardonCommand.ERROR_NOT_BANNED.create();
        }
        return i;
    }
    
    static {
        ERROR_NOT_BANNED = new SimpleCommandExceptionType(Component.translatable("commands.pardon.failed"));
    }
}
