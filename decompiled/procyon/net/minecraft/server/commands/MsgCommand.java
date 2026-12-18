// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.commands;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Iterator;
import net.minecraft.server.players.PlayerList;
import net.minecraft.network.chat.OutgoingChatMessage;
import net.minecraft.network.chat.ChatType;
import net.minecraft.network.chat.PlayerChatMessage;
import com.mojang.brigadier.tree.LiteralCommandNode;
import com.mojang.brigadier.tree.CommandNode;
import net.minecraft.server.level.ServerPlayer;
import java.util.Collection;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.arguments.MessageArgument;
import com.mojang.brigadier.arguments.ArgumentType;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.Commands;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.CommandDispatcher;

public class MsgCommand
{
    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        final LiteralCommandNode<CommandSourceStack> literalCommandNode = dispatcher.register(Commands.literal("msg").then(Commands.argument("targets", (ArgumentType<Object>)EntityArgument.players()).then(Commands.argument("message", (ArgumentType<Object>)MessageArgument.message()).executes(context -> {
            final Collection<ServerPlayer> players = EntityArgument.getPlayers(context, "targets");
            if (!players.isEmpty()) {
                MessageArgument.resolveChatMessage(context, "message", message -> sendMessage(context.getSource(), players, message));
            }
            return players.size();
        }))));
        dispatcher.register(Commands.literal("tell").redirect((CommandNode<CommandSourceStack>)literalCommandNode));
        dispatcher.register(Commands.literal("w").redirect((CommandNode<CommandSourceStack>)literalCommandNode));
    }
    
    private static void sendMessage(final CommandSourceStack source, final Collection<ServerPlayer> targets, final PlayerChatMessage message) {
        final ChatType.Bound bound = ChatType.bind(ChatType.MSG_COMMAND_INCOMING, source);
        final OutgoingChatMessage outgoingChatMessage = OutgoingChatMessage.create(message);
        boolean flag = false;
        for (final ServerPlayer serverPlayer : targets) {
            final ChatType.Bound bound2 = ChatType.bind(ChatType.MSG_COMMAND_OUTGOING, source).withTargetName(serverPlayer.getDisplayName());
            source.sendChatMessage(outgoingChatMessage, false, bound2);
            final boolean shouldFilterMessageTo = source.shouldFilterMessageTo(serverPlayer);
            serverPlayer.sendChatMessage(outgoingChatMessage, shouldFilterMessageTo, bound);
            flag |= (shouldFilterMessageTo && message.isFullyFiltered());
        }
        if (flag) {
            source.sendSystemMessage(PlayerList.CHAT_FILTERED_FULL);
        }
    }
}
