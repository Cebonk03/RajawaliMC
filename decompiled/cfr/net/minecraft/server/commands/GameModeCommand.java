/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import io.papermc.paper.adventure.PaperAdventure;
import java.util.Collection;
import java.util.Collections;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.GameModeArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.PermissionCheck;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.gamerules.GameRules;
import org.bukkit.event.player.PlayerGameModeChangeEvent;

public class GameModeCommand {
    public static final PermissionCheck PERMISSION_CHECK = new PermissionCheck.Require(Permissions.COMMANDS_GAMEMASTER);
    private static transient /* synthetic */ String QVIzbEDXHe = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("gamemode").requires(Commands.hasPermission(PERMISSION_CHECK))).then(((RequiredArgumentBuilder)Commands.argument("gamemode", GameModeArgument.gameMode()).executes(context -> GameModeCommand.setMode(context, Collections.singleton(((CommandSourceStack)context.getSource()).getPlayerOrException()), GameModeArgument.getGameMode(context, "gamemode")))).then(Commands.argument("target", EntityArgument.players()).executes(context -> GameModeCommand.setMode(context, EntityArgument.getPlayers(context, "target"), GameModeArgument.getGameMode(context, "gamemode"))))));
    }

    private static void logGamemodeChange(CommandSourceStack source, ServerPlayer player, GameType gameType) {
        MutableComponent component = Component.translatable("gameMode." + gameType.getName());
        if (source.getEntity() == player) {
            source.sendSuccess(() -> Component.translatable("commands.gamemode.success.self", component), true);
        } else {
            if (source.getLevel().getGameRules().get(GameRules.SEND_COMMAND_FEEDBACK).booleanValue()) {
                player.sendSystemMessage(Component.translatable("gameMode.changed", component));
            }
            source.sendSuccess(() -> Component.translatable("commands.gamemode.success.other", player.getDisplayName(), component), true);
        }
    }

    private static int setMode(CommandContext<CommandSourceStack> context, Collection<ServerPlayer> players, GameType gameType) {
        int i = 0;
        for (ServerPlayer serverPlayer : players) {
            if (!GameModeCommand.setGameMode(context.getSource(), serverPlayer, gameType)) continue;
            ++i;
        }
        return i;
    }

    public static void setGameMode(ServerPlayer player, GameType gameMode) {
        GameModeCommand.setGameMode(player.createCommandSourceStack(), player, gameMode);
    }

    private static boolean setGameMode(CommandSourceStack source, ServerPlayer player, GameType gameMode) {
        return GameModeCommand.setGameMode(source, player, gameMode, PlayerGameModeChangeEvent.Cause.COMMAND);
    }

    public static boolean setGameMode(CommandSourceStack source, ServerPlayer player, GameType gameMode, PlayerGameModeChangeEvent.Cause cause) {
        PlayerGameModeChangeEvent event = player.setGameMode(gameMode, cause, null);
        if (event != null && !event.isCancelled()) {
            GameModeCommand.logGamemodeChange(source, player, gameMode);
            return true;
        }
        if (event != null && event.cancelMessage() != null) {
            source.sendSuccess(() -> PaperAdventure.asVanilla(event.cancelMessage()), true);
            return false;
        }
        return false;
    }
}

