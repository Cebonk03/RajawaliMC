// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.commands;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.valueproviders.IntProvider;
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

public class WeatherCommand
{
    private static final int DEFAULT_TIME = -1;
    
    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register((LiteralArgumentBuilder<CommandSourceStack>)Commands.literal("weather").requires((Predicate<CommandSourceStack>)Commands.hasPermission(Commands.LEVEL_GAMEMASTERS)).then(Commands.literal("clear").executes(commandContext -> setClear(commandContext.getSource(), -1)).then(Commands.argument("duration", (ArgumentType<Object>)TimeArgument.time(1)).executes(context -> setClear(context.getSource(), IntegerArgumentType.getInteger(context, "duration"))))).then(Commands.literal("rain").executes(context -> setRain(context.getSource(), -1)).then(Commands.argument("duration", (ArgumentType<Object>)TimeArgument.time(1)).executes(context -> setRain(context.getSource(), IntegerArgumentType.getInteger(context, "duration"))))).then(Commands.literal("thunder").executes(context -> setThunder(context.getSource(), -1)).then(Commands.argument("duration", (ArgumentType<Object>)TimeArgument.time(1)).executes(context -> setThunder(context.getSource(), IntegerArgumentType.getInteger(context, "duration"))))));
    }
    
    private static int getDuration(final CommandSourceStack source, final int time, final IntProvider timeProvider) {
        return (time == -1) ? timeProvider.sample(source.getLevel().getRandom()) : time;
    }
    
    private static int setClear(final CommandSourceStack source, final int time) {
        source.getLevel().setWeatherParameters(getDuration(source, time, ServerLevel.RAIN_DELAY), 0, false, false);
        source.sendSuccess(() -> Component.translatable("commands.weather.set.clear"), true);
        return time;
    }
    
    private static int setRain(final CommandSourceStack source, final int time) {
        source.getLevel().setWeatherParameters(0, getDuration(source, time, ServerLevel.RAIN_DURATION), true, false);
        source.sendSuccess(() -> Component.translatable("commands.weather.set.rain"), true);
        return time;
    }
    
    private static int setThunder(final CommandSourceStack source, final int time) {
        source.getLevel().setWeatherParameters(0, getDuration(source, time, ServerLevel.THUNDER_DURATION), true, true);
        source.sendSuccess(() -> Component.translatable("commands.weather.set.thunder"), true);
        return time;
    }
}
