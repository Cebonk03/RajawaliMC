// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.commands;

import com.mojang.brigadier.Message;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.server.level.ServerPlayer;
import java.util.Iterator;
import net.minecraft.server.players.UserBanList;
import org.bukkit.event.player.PlayerKickEvent;
import java.util.Date;
import net.minecraft.server.players.UserBanListEntry;
import net.minecraft.server.players.NameAndId;
import java.util.Collection;
import net.minecraft.commands.arguments.MessageArgument;
import net.minecraft.network.chat.Component;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.arguments.ArgumentType;
import net.minecraft.commands.arguments.GameProfileArgument;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import java.util.function.Predicate;
import net.minecraft.commands.Commands;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;

public class BanPlayerCommands
{
    private static final SimpleCommandExceptionType ERROR_ALREADY_BANNED;
    
    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register((LiteralArgumentBuilder<CommandSourceStack>)Commands.literal("ban").requires((Predicate<CommandSourceStack>)Commands.hasPermission(Commands.LEVEL_ADMINS)).then(Commands.argument("targets", (ArgumentType<Object>)GameProfileArgument.gameProfile()).executes(commandContext -> banPlayers(commandContext.getSource(), GameProfileArgument.getGameProfiles(commandContext, "targets"), null)).then(Commands.argument("reason", (ArgumentType<Object>)MessageArgument.message()).executes(context -> banPlayers(context.getSource(), GameProfileArgument.getGameProfiles(context, "targets"), MessageArgument.getMessage(context, "reason"))))));
    }
    
    private static int banPlayers(final CommandSourceStack source, final Collection<NameAndId> players, final Component reason) throws CommandSyntaxException {
        final UserBanList bans = source.getServer().getPlayerList().getBans();
        int i = 0;
        for (final NameAndId nameAndId : players) {
            if (!bans.isBanned(nameAndId)) {
                final UserBanListEntry userBanListEntry = new UserBanListEntry(nameAndId, null, source.getTextName(), null, (reason == null) ? null : reason.getString());
                bans.add(userBanListEntry);
                ++i;
                source.sendSuccess(() -> Component.translatable("commands.ban.success", Component.literal(nameAndId.name()), userBanListEntry.getReasonMessage()), true);
                final ServerPlayer player = source.getServer().getPlayerList().getPlayer(nameAndId.id());
                if (player == null) {
                    continue;
                }
                player.connection.disconnect(Component.translatable("multiplayer.disconnect.banned"), PlayerKickEvent.Cause.BANNED);
            }
        }
        if (i == 0) {
            throw BanPlayerCommands.ERROR_ALREADY_BANNED.create();
        }
        return i;
    }
    
    static {
        ERROR_ALREADY_BANNED = new SimpleCommandExceptionType(Component.translatable("commands.ban.failed"));
    }
}
