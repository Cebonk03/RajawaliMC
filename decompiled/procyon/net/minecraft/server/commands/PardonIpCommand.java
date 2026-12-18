// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.commands;

import com.mojang.brigadier.Message;
import java.util.concurrent.CompletableFuture;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.server.players.IpBanList;
import net.minecraft.network.chat.Component;
import com.google.common.net.InetAddresses;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.SharedSuggestionProvider;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import java.util.function.Predicate;
import net.minecraft.commands.Commands;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;

public class PardonIpCommand
{
    private static final SimpleCommandExceptionType ERROR_INVALID;
    private static final SimpleCommandExceptionType ERROR_NOT_BANNED;
    
    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register((LiteralArgumentBuilder<CommandSourceStack>)Commands.literal("pardon-ip").requires((Predicate<CommandSourceStack>)Commands.hasPermission(Commands.LEVEL_ADMINS)).then(Commands.argument("target", (ArgumentType<Object>)StringArgumentType.word()).suggests((commandContext, suggestionsBuilder) -> SharedSuggestionProvider.suggest(commandContext.getSource().getServer().getPlayerList().getIpBans().getUserList(), suggestionsBuilder)).executes(commandContext -> unban(commandContext.getSource(), StringArgumentType.getString(commandContext, "target")))));
    }
    
    private static int unban(final CommandSourceStack source, final String ipAddress) throws CommandSyntaxException {
        if (!InetAddresses.isInetAddress(ipAddress)) {
            throw PardonIpCommand.ERROR_INVALID.create();
        }
        final IpBanList ipBans = source.getServer().getPlayerList().getIpBans();
        if (!ipBans.isBanned(ipAddress)) {
            throw PardonIpCommand.ERROR_NOT_BANNED.create();
        }
        ipBans.remove(ipAddress);
        source.sendSuccess(() -> Component.translatable("commands.pardonip.success", ipAddress), true);
        return 1;
    }
    
    static {
        ERROR_INVALID = new SimpleCommandExceptionType(Component.translatable("commands.pardonip.invalid"));
        ERROR_NOT_BANNED = new SimpleCommandExceptionType(Component.translatable("commands.pardonip.failed"));
    }
}
