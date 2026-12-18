// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.commands;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Iterator;
import org.bukkit.event.Event;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.event.world.TimeSkipEvent;
import java.util.List;
import io.papermc.paper.configuration.GlobalConfiguration;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.ArgumentType;
import net.minecraft.commands.arguments.TimeArgument;
import java.util.function.Predicate;
import net.minecraft.commands.Commands;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.CommandDispatcher;

public class TimeCommand
{
    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register((LiteralArgumentBuilder<CommandSourceStack>)Commands.literal("time").requires((Predicate<CommandSourceStack>)Commands.hasPermission(Commands.LEVEL_GAMEMASTERS)).then(Commands.literal("set").then(Commands.literal("day").executes(context -> setTime(context.getSource(), 1000))).then(Commands.literal("noon").executes(context -> setTime(context.getSource(), 6000))).then(Commands.literal("night").executes(context -> setTime(context.getSource(), 13000))).then(Commands.literal("midnight").executes(context -> setTime(context.getSource(), 18000))).then(Commands.argument("time", (ArgumentType<Object>)TimeArgument.time()).executes(context -> setTime(context.getSource(), IntegerArgumentType.getInteger(context, "time"))))).then(Commands.literal("add").then(Commands.argument("time", (ArgumentType<Object>)TimeArgument.time()).executes(context -> addTime(context.getSource(), IntegerArgumentType.getInteger(context, "time"))))).then(Commands.literal("query").then(Commands.literal("daytime").executes(context -> queryTime(context.getSource(), getDayTime(context.getSource().getLevel())))).then(Commands.literal("gametime").executes(context -> queryTime(context.getSource(), (int)(context.getSource().getLevel().getGameTime() % 2147483647L)))).then(Commands.literal("day").executes(context -> queryTime(context.getSource(), (int)(context.getSource().getLevel().getDayCount() % 2147483647L))))));
    }
    
    private static int getDayTime(final ServerLevel level) {
        return (int)(level.getDayTime() % 24000L);
    }
    
    private static int queryTime(final CommandSourceStack source, final int time) {
        source.sendSuccess(() -> Component.translatable("commands.time.query", time), false);
        return time;
    }
    
    public static int setTime(final CommandSourceStack source, final int time) {
        for (final ServerLevel serverLevel : GlobalConfiguration.get().commands.timeCommandAffectsAllWorlds ? source.getServer().getAllLevels() : List.of(source.getLevel())) {
            final TimeSkipEvent event = new TimeSkipEvent(serverLevel.getWorld(), TimeSkipEvent.SkipReason.COMMAND, time - serverLevel.getDayTime());
            Bukkit.getPluginManager().callEvent(event);
            if (!event.isCancelled()) {
                serverLevel.setDayTime(serverLevel.getDayTime() + event.getSkipAmount());
            }
        }
        source.getServer().forceTimeSynchronization();
        source.sendSuccess(() -> Component.translatable("commands.time.set", time), true);
        return getDayTime(source.getLevel());
    }
    
    public static int addTime(final CommandSourceStack source, final int amount) {
        for (final ServerLevel serverLevel : GlobalConfiguration.get().commands.timeCommandAffectsAllWorlds ? source.getServer().getAllLevels() : List.of(source.getLevel())) {
            final TimeSkipEvent event = new TimeSkipEvent(serverLevel.getWorld(), TimeSkipEvent.SkipReason.COMMAND, amount);
            Bukkit.getPluginManager().callEvent(event);
            if (!event.isCancelled()) {
                serverLevel.setDayTime(serverLevel.getDayTime() + event.getSkipAmount());
            }
        }
        source.getServer().forceTimeSynchronization();
        final int dayTime = getDayTime(source.getLevel());
        source.sendSuccess(() -> Component.translatable("commands.time.set", dayTime), true);
        return dayTime;
    }
}
