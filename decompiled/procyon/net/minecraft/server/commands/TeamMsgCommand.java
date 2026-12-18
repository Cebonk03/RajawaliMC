// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.commands;

import com.mojang.brigadier.Message;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.HoverEvent;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Iterator;
import net.minecraft.network.chat.Component;
import net.minecraft.server.players.PlayerList;
import net.minecraft.network.chat.OutgoingChatMessage;
import net.minecraft.network.chat.ChatType;
import net.minecraft.network.chat.PlayerChatMessage;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.entity.Entity;
import com.mojang.brigadier.tree.LiteralCommandNode;
import com.mojang.brigadier.tree.CommandNode;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.server.level.ServerPlayer;
import java.util.List;
import com.mojang.brigadier.arguments.ArgumentType;
import net.minecraft.commands.arguments.MessageArgument;
import net.minecraft.commands.Commands;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import net.minecraft.network.chat.Style;

public class TeamMsgCommand
{
    private static final Style SUGGEST_STYLE;
    private static final SimpleCommandExceptionType ERROR_NOT_ON_TEAM;
    
    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        final LiteralCommandNode<CommandSourceStack> literalCommandNode = dispatcher.register(Commands.literal("teammsg").then(Commands.argument("message", (ArgumentType<Object>)MessageArgument.message()).executes(context -> {
            final CommandSourceStack commandSourceStack = context.getSource();
            final Entity entityOrException = commandSourceStack.getEntityOrException();
            final PlayerTeam team = entityOrException.getTeam();
            if (team == null) {
                throw TeamMsgCommand.ERROR_NOT_ON_TEAM.create();
            }
            else {
                final List<ServerPlayer> list = commandSourceStack.getServer().getPlayerList().getPlayers().stream().filter(player -> player == entityOrException || player.getTeam() == team).toList();
                if (!list.isEmpty()) {
                    MessageArgument.resolveChatMessage(context, "message", message -> sendMessage(commandSourceStack, entityOrException, team, list, message));
                }
                return list.size();
            }
        })));
        dispatcher.register(Commands.literal("tm").redirect((CommandNode<CommandSourceStack>)literalCommandNode));
    }
    
    private static void sendMessage(final CommandSourceStack source, final Entity sender, final PlayerTeam team, final List<ServerPlayer> teamMembers, final PlayerChatMessage message) {
        final Component component = team.getFormattedDisplayName().withStyle(TeamMsgCommand.SUGGEST_STYLE);
        final ChatType.Bound bound = ChatType.bind(ChatType.TEAM_MSG_COMMAND_INCOMING, source).withTargetName(component);
        final ChatType.Bound bound2 = ChatType.bind(ChatType.TEAM_MSG_COMMAND_OUTGOING, source).withTargetName(component);
        final OutgoingChatMessage outgoingChatMessage = OutgoingChatMessage.create(message);
        boolean flag = false;
        for (final ServerPlayer serverPlayer : teamMembers) {
            final ChatType.Bound bound3 = (serverPlayer == sender) ? bound2 : bound;
            final boolean shouldFilterMessageTo = source.shouldFilterMessageTo(serverPlayer);
            serverPlayer.sendChatMessage(outgoingChatMessage, shouldFilterMessageTo, bound3);
            flag |= (shouldFilterMessageTo && message.isFullyFiltered());
        }
        if (flag) {
            source.sendSystemMessage(PlayerList.CHAT_FILTERED_FULL);
        }
    }
    
    static {
        SUGGEST_STYLE = Style.EMPTY.withHoverEvent(new HoverEvent.ShowText(Component.translatable("chat.type.team.hover"))).withClickEvent(new ClickEvent.SuggestCommand("/teammsg "));
        ERROR_NOT_ON_TEAM = new SimpleCommandExceptionType(Component.translatable("commands.teammsg.failed.noteam"));
    }
}
