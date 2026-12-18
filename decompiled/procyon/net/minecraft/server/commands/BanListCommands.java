// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.commands;

import net.minecraft.server.players.StoredUserList;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.context.CommandContext;
import java.util.Iterator;
import net.minecraft.network.chat.Component;
import net.minecraft.server.players.PlayerList;
import net.minecraft.server.players.BanListEntry;
import java.util.Collection;
import com.google.common.collect.Lists;
import com.google.common.collect.Iterables;
import java.util.function.Predicate;
import net.minecraft.commands.Commands;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.CommandDispatcher;

public class BanListCommands
{
    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register((LiteralArgumentBuilder<CommandSourceStack>)Commands.literal("banlist").requires((Predicate<CommandSourceStack>)Commands.hasPermission(Commands.LEVEL_ADMINS)).executes(context -> {
            final PlayerList playerList = context.getSource().getServer().getPlayerList();
            return showList(context.getSource(), (Collection<? extends BanListEntry<?>>)Lists.newArrayList(Iterables.concat((Iterable<?>)playerList.getBans().getEntries(), (Iterable<?>)playerList.getIpBans().getEntries())));
        }).then(Commands.literal("ips").executes(context -> showList(context.getSource(), ((StoredUserList<K, ? extends BanListEntry<?>>)context.getSource().getServer().getPlayerList().getIpBans()).getEntries()))).then(Commands.literal("players").executes(context -> showList(context.getSource(), ((StoredUserList<K, ? extends BanListEntry<?>>)context.getSource().getServer().getPlayerList().getBans()).getEntries()))));
    }
    
    private static int showList(final CommandSourceStack source, final Collection<? extends BanListEntry<?>> bannedPlayerList) {
        if (bannedPlayerList.isEmpty()) {
            source.sendSuccess(() -> Component.translatable("commands.banlist.none"), false);
        }
        else {
            source.sendSuccess(() -> Component.translatable("commands.banlist.list", bannedPlayerList.size()), false);
            for (final BanListEntry<?> banListEntry : bannedPlayerList) {
                source.sendSuccess(() -> Component.translatable("commands.banlist.entry", banListEntry.getDisplayName(), banListEntry.getSource(), banListEntry.getReasonMessage()), false);
            }
        }
        return bannedPlayerList.size();
    }
}
