// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.commands;

import com.mojang.brigadier.Message;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Iterator;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.common.ClientboundTransferPacket;
import net.minecraft.commands.arguments.EntityArgument;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.server.level.ServerPlayer;
import java.util.Collection;
import java.util.List;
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

public class TransferCommand
{
    private static final SimpleCommandExceptionType ERROR_NO_PLAYERS;
    
    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register((LiteralArgumentBuilder<CommandSourceStack>)Commands.literal("transfer").requires((Predicate<CommandSourceStack>)Commands.hasPermission(Commands.LEVEL_ADMINS)).then(Commands.argument("hostname", (ArgumentType<Object>)StringArgumentType.string()).executes(commandContext -> transfer(commandContext.getSource(), StringArgumentType.getString(commandContext, "hostname"), 25565, List.of(commandContext.getSource().getPlayerOrException()))).then(Commands.argument("port", (ArgumentType<Object>)IntegerArgumentType.integer(1, 65535)).executes(commandContext -> transfer(commandContext.getSource(), StringArgumentType.getString(commandContext, "hostname"), IntegerArgumentType.getInteger(commandContext, "port"), List.of(commandContext.getSource().getPlayerOrException()))).then(Commands.argument("players", (ArgumentType<Object>)EntityArgument.players()).executes(commandContext -> transfer(commandContext.getSource(), StringArgumentType.getString(commandContext, "hostname"), IntegerArgumentType.getInteger(commandContext, "port"), EntityArgument.getPlayers(commandContext, "players")))))));
    }
    
    private static int transfer(final CommandSourceStack source, final String hostname, final int port, final Collection<ServerPlayer> players) throws CommandSyntaxException {
        if (players.isEmpty()) {
            throw TransferCommand.ERROR_NO_PLAYERS.create();
        }
        for (final ServerPlayer serverPlayer : players) {
            serverPlayer.connection.send(new ClientboundTransferPacket(hostname, port));
        }
        if (players.size() == 1) {
            source.sendSuccess(() -> Component.translatable("commands.transfer.success.single", players.iterator().next().getDisplayName(), hostname, port), true);
        }
        else {
            source.sendSuccess(() -> Component.translatable("commands.transfer.success.multiple", players.size(), hostname, port), true);
        }
        return players.size();
    }
    
    static {
        ERROR_NO_PLAYERS = new SimpleCommandExceptionType(Component.translatable("commands.transfer.error.no_players"));
    }
}
