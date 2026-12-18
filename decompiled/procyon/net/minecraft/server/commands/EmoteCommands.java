// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.commands;

import net.minecraft.network.chat.PlayerChatMessage;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.server.players.PlayerList;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.network.chat.ChatType;
import com.mojang.brigadier.arguments.ArgumentType;
import net.minecraft.commands.arguments.MessageArgument;
import net.minecraft.commands.Commands;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.CommandDispatcher;

public class EmoteCommands
{
    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("me").then(Commands.argument("action", (ArgumentType<Object>)MessageArgument.message()).executes(context -> {
            MessageArgument.resolveChatMessage(context, "action", message -> {
                final CommandSourceStack commandSourceStack = context.getSource();
                final PlayerList playerList = commandSourceStack.getServer().getPlayerList();
                playerList.broadcastChatMessage(message, commandSourceStack, ChatType.bind(ChatType.EMOTE_COMMAND, commandSourceStack));
                return;
            });
            return 1;
        })));
    }
}
