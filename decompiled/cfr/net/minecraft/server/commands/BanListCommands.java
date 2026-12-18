/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server.commands;

import com.google.common.collect.Iterables;
import com.google.common.collect.Lists;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import java.util.Collection;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.players.BanListEntry;
import net.minecraft.server.players.PlayerList;

public class BanListCommands {
    private static transient /* synthetic */ String IolROYUsOg = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("banlist").requires(Commands.hasPermission(Commands.LEVEL_ADMINS))).executes(context -> {
            PlayerList playerList = ((CommandSourceStack)context.getSource()).getServer().getPlayerList();
            return BanListCommands.showList((CommandSourceStack)context.getSource(), Lists.newArrayList(Iterables.concat(playerList.getBans().getEntries(), playerList.getIpBans().getEntries())));
        })).then(Commands.literal("ips").executes(context -> BanListCommands.showList((CommandSourceStack)context.getSource(), ((CommandSourceStack)context.getSource()).getServer().getPlayerList().getIpBans().getEntries())))).then(Commands.literal("players").executes(context -> BanListCommands.showList((CommandSourceStack)context.getSource(), ((CommandSourceStack)context.getSource()).getServer().getPlayerList().getBans().getEntries()))));
    }

    private static int showList(CommandSourceStack source, Collection<? extends BanListEntry<?>> bannedPlayerList) {
        if (bannedPlayerList.isEmpty()) {
            source.sendSuccess(() -> Component.translatable("commands.banlist.none"), false);
        } else {
            source.sendSuccess(() -> Component.translatable("commands.banlist.list", bannedPlayerList.size()), false);
            for (BanListEntry<?> banListEntry : bannedPlayerList) {
                source.sendSuccess(() -> Component.translatable("commands.banlist.entry", banListEntry.getDisplayName(), banListEntry.getSource(), banListEntry.getReasonMessage()), false);
            }
        }
        return bannedPlayerList.size();
    }
}

