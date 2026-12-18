// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.commands;

import com.mojang.brigadier.Message;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.arguments.ArgumentType;
import net.minecraft.commands.arguments.EntityArgument;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import net.minecraft.world.entity.Entity;
import java.util.function.Predicate;
import net.minecraft.commands.Commands;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;

public class SpectateCommand
{
    private static final SimpleCommandExceptionType ERROR_SELF;
    private static final DynamicCommandExceptionType ERROR_NOT_SPECTATOR;
    private static final DynamicCommandExceptionType ERROR_CANNOT_SPECTATE;
    
    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register((LiteralArgumentBuilder<CommandSourceStack>)Commands.literal("spectate").requires((Predicate<CommandSourceStack>)Commands.hasPermission(Commands.LEVEL_GAMEMASTERS)).executes(context -> spectate(context.getSource(), null, context.getSource().getPlayerOrException())).then(Commands.argument("target", (ArgumentType<Object>)EntityArgument.entity()).executes(context -> spectate(context.getSource(), EntityArgument.getEntity(context, "target"), context.getSource().getPlayerOrException())).then(Commands.argument("player", (ArgumentType<Object>)EntityArgument.player()).executes(context -> spectate(context.getSource(), EntityArgument.getEntity(context, "target"), EntityArgument.getPlayer(context, "player"))))));
    }
    
    private static int spectate(final CommandSourceStack source, final Entity target, final ServerPlayer player) throws CommandSyntaxException {
        if (player == target) {
            throw SpectateCommand.ERROR_SELF.create();
        }
        if (!player.isSpectator()) {
            throw SpectateCommand.ERROR_NOT_SPECTATOR.create(player.getDisplayName());
        }
        if (target != null && target.getType().clientTrackingRange() == 0) {
            throw SpectateCommand.ERROR_CANNOT_SPECTATE.create(target.getDisplayName());
        }
        player.setCamera(target);
        if (target != null) {
            source.sendSuccess(() -> Component.translatable("commands.spectate.success.started", target.getDisplayName()), false);
        }
        else {
            source.sendSuccess(() -> Component.translatable("commands.spectate.success.stopped"), false);
        }
        return 1;
    }
    
    static {
        ERROR_SELF = new SimpleCommandExceptionType(Component.translatable("commands.spectate.self"));
        ERROR_NOT_SPECTATOR = new DynamicCommandExceptionType(player -> Component.translatableEscape("commands.spectate.not_spectator", player));
        ERROR_CANNOT_SPECTATE = new DynamicCommandExceptionType(player -> Component.translatableEscape("commands.spectate.cannot_spectate", player));
    }
}
