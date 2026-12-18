// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.commands;

import com.mojang.brigadier.Message;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Iterator;
import org.bukkit.event.player.PlayerKickEvent;
import net.minecraft.server.level.ServerPlayer;
import java.util.Collection;
import net.minecraft.commands.arguments.MessageArgument;
import net.minecraft.network.chat.Component;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.arguments.ArgumentType;
import net.minecraft.commands.arguments.EntityArgument;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import java.util.function.Predicate;
import net.minecraft.commands.Commands;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;

public class KickCommand
{
    private static final SimpleCommandExceptionType ERROR_KICKING_OWNER;
    private static final SimpleCommandExceptionType ERROR_SINGLEPLAYER;
    
    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register((LiteralArgumentBuilder<CommandSourceStack>)Commands.literal("kick").requires((Predicate<CommandSourceStack>)Commands.hasPermission(Commands.LEVEL_ADMINS)).then(Commands.argument("targets", (ArgumentType<Object>)EntityArgument.players()).executes(commandContext -> kickPlayers(commandContext.getSource(), EntityArgument.getPlayers(commandContext, "targets"), Component.translatable("multiplayer.disconnect.kicked"))).then(Commands.argument("reason", (ArgumentType<Object>)MessageArgument.message()).executes(context -> kickPlayers(context.getSource(), EntityArgument.getPlayers(context, "targets"), MessageArgument.getMessage(context, "reason"))))));
    }
    
    private static int kickPlayers(final CommandSourceStack source, final Collection<ServerPlayer> players, final Component reason) throws CommandSyntaxException {
        if (!source.getServer().isPublished()) {
            throw KickCommand.ERROR_SINGLEPLAYER.create();
        }
        int i = 0;
        for (final ServerPlayer serverPlayer : players) {
            if (!source.getServer().isSingleplayerOwner(serverPlayer.nameAndId())) {
                serverPlayer.connection.disconnect(reason, PlayerKickEvent.Cause.KICK_COMMAND);
                source.sendSuccess(() -> Component.translatable("commands.kick.success", serverPlayer.getDisplayName(), reason), true);
                ++i;
            }
        }
        if (i == 0) {
            throw KickCommand.ERROR_KICKING_OWNER.create();
        }
        return i;
    }
    
    static {
        ERROR_KICKING_OWNER = new SimpleCommandExceptionType(Component.translatable("commands.kick.owner.failed"));
        ERROR_SINGLEPLAYER = new SimpleCommandExceptionType(Component.translatable("commands.kick.singleplayer.failed"));
    }
}
