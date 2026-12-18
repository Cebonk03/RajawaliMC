// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.commands;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.world.entity.monster.warden.WardenSpawnTracker;
import java.util.Iterator;
import net.minecraft.network.chat.Component;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.world.entity.player.Player;
import java.util.Collection;
import com.google.common.collect.ImmutableList;
import java.util.function.Predicate;
import net.minecraft.commands.Commands;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.CommandDispatcher;

public class WardenSpawnTrackerCommand
{
    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register((LiteralArgumentBuilder<CommandSourceStack>)Commands.literal("warden_spawn_tracker").requires((Predicate<CommandSourceStack>)Commands.hasPermission(Commands.LEVEL_GAMEMASTERS)).then(Commands.literal("clear").executes(commandContext -> resetTracker(commandContext.getSource(), ImmutableList.of(commandContext.getSource().getPlayerOrException())))).then(Commands.literal("set").then(Commands.argument("warning_level", (ArgumentType<Object>)IntegerArgumentType.integer(0, 4)).executes(context -> setWarningLevel(context.getSource(), ImmutableList.of(context.getSource().getPlayerOrException()), IntegerArgumentType.getInteger(context, "warning_level"))))));
    }
    
    private static int setWarningLevel(final CommandSourceStack source, final Collection<? extends Player> targets, final int warningLevel) {
        for (final Player player : targets) {
            player.getWardenSpawnTracker().ifPresent(wardenSpawnTracker -> wardenSpawnTracker.setWarningLevel(warningLevel));
        }
        if (targets.size() == 1) {
            source.sendSuccess(() -> Component.translatable("commands.warden_spawn_tracker.set.success.single", targets.iterator().next().getDisplayName()), true);
        }
        else {
            source.sendSuccess(() -> Component.translatable("commands.warden_spawn_tracker.set.success.multiple", targets.size()), true);
        }
        return targets.size();
    }
    
    private static int resetTracker(final CommandSourceStack source, final Collection<? extends Player> targets) {
        for (final Player player : targets) {
            player.getWardenSpawnTracker().ifPresent(WardenSpawnTracker::reset);
        }
        if (targets.size() == 1) {
            source.sendSuccess(() -> Component.translatable("commands.warden_spawn_tracker.clear.success.single", targets.iterator().next().getDisplayName()), true);
        }
        else {
            source.sendSuccess(() -> Component.translatable("commands.warden_spawn_tracker.clear.success.multiple", targets.size()), true);
        }
        return targets.size();
    }
}
