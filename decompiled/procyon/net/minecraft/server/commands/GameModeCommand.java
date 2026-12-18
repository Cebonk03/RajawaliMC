// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.commands;

import net.minecraft.server.permissions.Permissions;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import io.papermc.paper.adventure.PaperAdventure;
import org.bukkit.event.player.PlayerGameModeChangeEvent;
import java.util.Iterator;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.GameType;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.server.level.ServerPlayer;
import java.util.Collection;
import com.mojang.brigadier.context.CommandContext;
import java.util.Collections;
import com.mojang.brigadier.arguments.ArgumentType;
import net.minecraft.commands.arguments.GameModeArgument;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import java.util.function.Predicate;
import net.minecraft.commands.Commands;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.server.permissions.PermissionCheck;

public class GameModeCommand
{
    public static final PermissionCheck PERMISSION_CHECK;
    
    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register((LiteralArgumentBuilder<CommandSourceStack>)Commands.literal("gamemode").requires((Predicate<CommandSourceStack>)Commands.hasPermission(GameModeCommand.PERMISSION_CHECK)).then(Commands.argument("gamemode", (ArgumentType<Object>)GameModeArgument.gameMode()).executes(context -> setMode(context, Collections.singleton(context.getSource().getPlayerOrException()), GameModeArgument.getGameMode(context, "gamemode"))).then(Commands.argument("target", (ArgumentType<Object>)EntityArgument.players()).executes(context -> setMode(context, EntityArgument.getPlayers(context, "target"), GameModeArgument.getGameMode(context, "gamemode"))))));
    }
    
    private static void logGamemodeChange(final CommandSourceStack source, final ServerPlayer player, final GameType gameType) {
        final Component component = Component.translatable("gameMode." + gameType.getName());
        if (source.getEntity() == player) {
            source.sendSuccess(() -> Component.translatable("commands.gamemode.success.self", component), true);
        }
        else {
            if (source.getLevel().getGameRules().get(GameRules.SEND_COMMAND_FEEDBACK)) {
                player.sendSystemMessage(Component.translatable("gameMode.changed", component));
            }
            source.sendSuccess(() -> Component.translatable("commands.gamemode.success.other", player.getDisplayName(), component), true);
        }
    }
    
    private static int setMode(final CommandContext<CommandSourceStack> context, final Collection<ServerPlayer> players, final GameType gameType) {
        int i = 0;
        for (final ServerPlayer serverPlayer : players) {
            if (setGameMode(context.getSource(), serverPlayer, gameType)) {
                ++i;
            }
        }
        return i;
    }
    
    public static void setGameMode(final ServerPlayer player, final GameType gameMode) {
        setGameMode(player.createCommandSourceStack(), player, gameMode);
    }
    
    private static boolean setGameMode(final CommandSourceStack source, final ServerPlayer player, final GameType gameMode) {
        return setGameMode(source, player, gameMode, PlayerGameModeChangeEvent.Cause.COMMAND);
    }
    
    public static boolean setGameMode(final CommandSourceStack source, final ServerPlayer player, final GameType gameMode, final PlayerGameModeChangeEvent.Cause cause) {
        final PlayerGameModeChangeEvent event = player.setGameMode(gameMode, cause, null);
        if (event != null && !event.isCancelled()) {
            logGamemodeChange(source, player, gameMode);
            return true;
        }
        if (event != null && event.cancelMessage() != null) {
            source.sendSuccess(() -> PaperAdventure.asVanilla(event.cancelMessage()), true);
            return false;
        }
        return false;
    }
    
    static {
        PERMISSION_CHECK = new PermissionCheck.Require(Permissions.COMMANDS_GAMEMASTER);
    }
}
