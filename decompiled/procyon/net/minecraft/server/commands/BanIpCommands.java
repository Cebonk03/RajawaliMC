// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.commands;

import com.mojang.brigadier.Message;
import java.util.Iterator;
import net.minecraft.server.players.IpBanList;
import org.bukkit.event.player.PlayerKickEvent;
import net.minecraft.world.entity.Entity;
import java.util.List;
import net.minecraft.commands.arguments.selector.EntitySelector;
import java.util.Date;
import net.minecraft.server.players.IpBanListEntry;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.server.level.ServerPlayer;
import com.google.common.net.InetAddresses;
import net.minecraft.commands.arguments.MessageArgument;
import net.minecraft.network.chat.Component;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import java.util.function.Predicate;
import net.minecraft.commands.Commands;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;

public class BanIpCommands
{
    private static final SimpleCommandExceptionType ERROR_INVALID_IP;
    private static final SimpleCommandExceptionType ERROR_ALREADY_BANNED;
    
    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register((LiteralArgumentBuilder<CommandSourceStack>)Commands.literal("ban-ip").requires((Predicate<CommandSourceStack>)Commands.hasPermission(Commands.LEVEL_ADMINS)).then(Commands.argument("target", (ArgumentType<Object>)StringArgumentType.word()).executes(commandContext -> banIpOrName(commandContext.getSource(), StringArgumentType.getString(commandContext, "target"), null)).then(Commands.argument("reason", (ArgumentType<Object>)MessageArgument.message()).executes(context -> banIpOrName(context.getSource(), StringArgumentType.getString(context, "target"), MessageArgument.getMessage(context, "reason"))))));
    }
    
    private static int banIpOrName(final CommandSourceStack source, final String username, final Component reason) throws CommandSyntaxException {
        if (InetAddresses.isInetAddress(username)) {
            return banIp(source, username, reason);
        }
        final ServerPlayer playerByName = source.getServer().getPlayerList().getPlayerByName(username);
        if (playerByName != null) {
            return banIp(source, playerByName.getIpAddress(), reason);
        }
        throw BanIpCommands.ERROR_INVALID_IP.create();
    }
    
    private static int banIp(final CommandSourceStack source, final String ip, final Component reason) throws CommandSyntaxException {
        final IpBanList ipBans = source.getServer().getPlayerList().getIpBans();
        if (ipBans.isBanned(ip)) {
            throw BanIpCommands.ERROR_ALREADY_BANNED.create();
        }
        final List<ServerPlayer> playersWithAddress = source.getServer().getPlayerList().getPlayersWithAddress(ip);
        final IpBanListEntry ipBanListEntry = new IpBanListEntry(ip, null, source.getTextName(), null, (reason == null) ? null : reason.getString());
        ipBans.add(ipBanListEntry);
        source.sendSuccess(() -> Component.translatable("commands.banip.success", ip, ipBanListEntry.getReasonMessage()), true);
        if (!playersWithAddress.isEmpty()) {
            source.sendSuccess(() -> Component.translatable("commands.banip.info", playersWithAddress.size(), EntitySelector.joinNames(playersWithAddress)), true);
        }
        for (final ServerPlayer serverPlayer : playersWithAddress) {
            serverPlayer.connection.disconnect(Component.translatable("multiplayer.disconnect.ip_banned"), PlayerKickEvent.Cause.IP_BANNED);
        }
        return playersWithAddress.size();
    }
    
    static {
        ERROR_INVALID_IP = new SimpleCommandExceptionType(Component.translatable("commands.banip.invalid"));
        ERROR_ALREADY_BANNED = new SimpleCommandExceptionType(Component.translatable("commands.banip.failed"));
    }
}
