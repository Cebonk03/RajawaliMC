// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.commands;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.server.players.PlayerList;
import java.util.Collection;
import net.minecraft.network.chat.ComponentUtils;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import java.util.function.Function;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.commands.Commands;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.CommandDispatcher;

public class ListPlayersCommand
{
    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register((LiteralArgumentBuilder<CommandSourceStack>)Commands.literal("list").executes(context -> listPlayers(context.getSource())).then(Commands.literal("uuids").executes(context -> listPlayersWithUuids(context.getSource()))));
    }
    
    private static int listPlayers(final CommandSourceStack source) {
        return format(source, Player::getDisplayName);
    }
    
    private static int listPlayersWithUuids(final CommandSourceStack source) {
        return format(source, player -> Component.translatable("commands.list.nameAndId", player.getName(), Component.translationArg(player.getGameProfile().id())));
    }
    
    private static int format(final CommandSourceStack source, final Function<ServerPlayer, Component> nameExtractor) {
        final PlayerList playerList = source.getServer().getPlayerList();
        List<ServerPlayer> playersTemp = playerList.getPlayers();
        if (source.getBukkitSender() instanceof final org.bukkit.entity.Player sender) {
            playersTemp = playersTemp.stream().filter(ep -> sender.canSee(ep.getBukkitEntity())).collect((Collector<? super Object, ?, List<ServerPlayer>>)Collectors.toList());
        }
        final List<ServerPlayer> players = playersTemp;
        final Component component = ComponentUtils.formatList(players, nameExtractor);
        source.sendSuccess(() -> Component.translatable("commands.list.players", players.size(), playerList.getMaxPlayers(), component), false);
        return players.size();
    }
}
