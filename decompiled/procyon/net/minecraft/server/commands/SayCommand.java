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
import java.util.function.Predicate;
import net.minecraft.commands.Commands;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.CommandDispatcher;

public class SayCommand
{
    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register((LiteralArgumentBuilder<CommandSourceStack>)Commands.literal("say").requires((Predicate<CommandSourceStack>)Commands.hasPermission(Commands.LEVEL_GAMEMASTERS)).then(Commands.argument("message", (ArgumentType<Object>)MessageArgument.message()).executes(commandContext -> {
            MessageArgument.resolveChatMessage(commandContext, "message", playerChatMessage -> {
                final CommandSourceStack commandSourceStack = commandContext.getSource();
                final PlayerList playerList = commandSourceStack.getServer().getPlayerList();
                playerList.broadcastChatMessage(playerChatMessage, commandSourceStack, ChatType.bind(ChatType.SAY_COMMAND, commandSourceStack));
                return;
            });
            return 1;
        })));
    }
}
