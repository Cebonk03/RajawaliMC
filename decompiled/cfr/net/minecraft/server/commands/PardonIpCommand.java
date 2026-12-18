/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server.commands;

import com.google.common.net.InetAddresses;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.server.players.IpBanList;

public class PardonIpCommand {
    private static final SimpleCommandExceptionType ERROR_INVALID = new SimpleCommandExceptionType(Component.translatable("commands.pardonip.invalid"));
    private static final SimpleCommandExceptionType ERROR_NOT_BANNED = new SimpleCommandExceptionType(Component.translatable("commands.pardonip.failed"));
    private static transient /* synthetic */ String xLDwtdkBte = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("pardon-ip").requires(Commands.hasPermission(Commands.LEVEL_ADMINS))).then(Commands.argument("target", StringArgumentType.word()).suggests((commandContext, suggestionsBuilder) -> SharedSuggestionProvider.suggest(((CommandSourceStack)commandContext.getSource()).getServer().getPlayerList().getIpBans().getUserList(), suggestionsBuilder)).executes(commandContext -> PardonIpCommand.unban((CommandSourceStack)commandContext.getSource(), StringArgumentType.getString(commandContext, "target")))));
    }

    private static int unban(CommandSourceStack source, String ipAddress) throws CommandSyntaxException {
        if (!InetAddresses.isInetAddress(ipAddress)) {
            throw ERROR_INVALID.create();
        }
        IpBanList ipBans = source.getServer().getPlayerList().getIpBans();
        if (!ipBans.isBanned(ipAddress)) {
            throw ERROR_NOT_BANNED.create();
        }
        ipBans.remove(ipAddress);
        source.sendSuccess(() -> Component.translatable("commands.pardonip.success", ipAddress), true);
        return 1;
    }
}

