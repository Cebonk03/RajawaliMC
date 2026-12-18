/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.util.Locale;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.TimeArgument;
import net.minecraft.commands.arguments.coordinates.Vec2Argument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.phys.Vec2;

public class WorldBorderCommand {
    private static final SimpleCommandExceptionType ERROR_SAME_CENTER = new SimpleCommandExceptionType(Component.translatable("commands.worldborder.center.failed"));
    private static final SimpleCommandExceptionType ERROR_SAME_SIZE = new SimpleCommandExceptionType(Component.translatable("commands.worldborder.set.failed.nochange"));
    private static final SimpleCommandExceptionType ERROR_TOO_SMALL = new SimpleCommandExceptionType(Component.translatable("commands.worldborder.set.failed.small"));
    private static final SimpleCommandExceptionType ERROR_TOO_BIG = new SimpleCommandExceptionType(Component.translatable("commands.worldborder.set.failed.big", Float.valueOf(5.999997E7f)));
    private static final SimpleCommandExceptionType ERROR_TOO_FAR_OUT = new SimpleCommandExceptionType(Component.translatable("commands.worldborder.set.failed.far", 2.9999984E7));
    private static final SimpleCommandExceptionType ERROR_SAME_WARNING_TIME = new SimpleCommandExceptionType(Component.translatable("commands.worldborder.warning.time.failed"));
    private static final SimpleCommandExceptionType ERROR_SAME_WARNING_DISTANCE = new SimpleCommandExceptionType(Component.translatable("commands.worldborder.warning.distance.failed"));
    private static final SimpleCommandExceptionType ERROR_SAME_DAMAGE_BUFFER = new SimpleCommandExceptionType(Component.translatable("commands.worldborder.damage.buffer.failed"));
    private static final SimpleCommandExceptionType ERROR_SAME_DAMAGE_AMOUNT = new SimpleCommandExceptionType(Component.translatable("commands.worldborder.damage.amount.failed"));
    private static transient /* synthetic */ String VWKWGiLtvs = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("worldborder").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))).then(Commands.literal("add").then((ArgumentBuilder<CommandSourceStack, ?>)((RequiredArgumentBuilder)Commands.argument("distance", DoubleArgumentType.doubleArg(-5.9999968E7, 5.9999968E7)).executes(context -> WorldBorderCommand.setSize((CommandSourceStack)context.getSource(), ((CommandSourceStack)context.getSource()).getLevel().getWorldBorder().getSize() + DoubleArgumentType.getDouble(context, "distance"), 0L))).then(Commands.argument("time", TimeArgument.time(0)).executes(context -> WorldBorderCommand.setSize((CommandSourceStack)context.getSource(), ((CommandSourceStack)context.getSource()).getLevel().getWorldBorder().getSize() + DoubleArgumentType.getDouble(context, "distance"), ((CommandSourceStack)context.getSource()).getLevel().getWorldBorder().getLerpTime() + (long)IntegerArgumentType.getInteger(context, "time"))))))).then(Commands.literal("set").then((ArgumentBuilder<CommandSourceStack, ?>)((RequiredArgumentBuilder)Commands.argument("distance", DoubleArgumentType.doubleArg(-5.9999968E7, 5.9999968E7)).executes(context -> WorldBorderCommand.setSize((CommandSourceStack)context.getSource(), DoubleArgumentType.getDouble(context, "distance"), 0L))).then(Commands.argument("time", TimeArgument.time(0)).executes(context -> WorldBorderCommand.setSize((CommandSourceStack)context.getSource(), DoubleArgumentType.getDouble(context, "distance"), IntegerArgumentType.getInteger(context, "time"))))))).then(Commands.literal("center").then((ArgumentBuilder<CommandSourceStack, ?>)Commands.argument("pos", Vec2Argument.vec2()).executes(context -> WorldBorderCommand.setCenter((CommandSourceStack)context.getSource(), Vec2Argument.getVec2(context, "pos")))))).then(((LiteralArgumentBuilder)Commands.literal("damage").then((ArgumentBuilder<CommandSourceStack, ?>)Commands.literal("amount").then((ArgumentBuilder<CommandSourceStack, ?>)Commands.argument("damagePerBlock", FloatArgumentType.floatArg(0.0f)).executes(context -> WorldBorderCommand.setDamageAmount((CommandSourceStack)context.getSource(), FloatArgumentType.getFloat(context, "damagePerBlock")))))).then(Commands.literal("buffer").then((ArgumentBuilder<CommandSourceStack, ?>)Commands.argument("distance", FloatArgumentType.floatArg(0.0f)).executes(context -> WorldBorderCommand.setDamageBuffer((CommandSourceStack)context.getSource(), FloatArgumentType.getFloat(context, "distance"))))))).then(Commands.literal("get").executes(context -> WorldBorderCommand.getSize((CommandSourceStack)context.getSource())))).then(((LiteralArgumentBuilder)Commands.literal("warning").then((ArgumentBuilder<CommandSourceStack, ?>)Commands.literal("distance").then((ArgumentBuilder<CommandSourceStack, ?>)Commands.argument("distance", IntegerArgumentType.integer(0)).executes(context -> WorldBorderCommand.setWarningDistance((CommandSourceStack)context.getSource(), IntegerArgumentType.getInteger(context, "distance")))))).then(Commands.literal("time").then((ArgumentBuilder<CommandSourceStack, ?>)Commands.argument("time", TimeArgument.time(0)).executes(context -> WorldBorderCommand.setWarningTime((CommandSourceStack)context.getSource(), IntegerArgumentType.getInteger(context, "time")))))));
    }

    private static int setDamageBuffer(CommandSourceStack source, float distance) throws CommandSyntaxException {
        WorldBorder worldBorder = source.getLevel().getWorldBorder();
        if (worldBorder.getSafeZone() == (double)distance) {
            throw ERROR_SAME_DAMAGE_BUFFER.create();
        }
        worldBorder.setSafeZone(distance);
        source.sendSuccess(() -> Component.translatable("commands.worldborder.damage.buffer.success", String.format(Locale.ROOT, "%.2f", Float.valueOf(distance))), true);
        return (int)distance;
    }

    private static int setDamageAmount(CommandSourceStack source, float damagePerBlock) throws CommandSyntaxException {
        WorldBorder worldBorder = source.getLevel().getWorldBorder();
        if (worldBorder.getDamagePerBlock() == (double)damagePerBlock) {
            throw ERROR_SAME_DAMAGE_AMOUNT.create();
        }
        worldBorder.setDamagePerBlock(damagePerBlock);
        source.sendSuccess(() -> Component.translatable("commands.worldborder.damage.amount.success", String.format(Locale.ROOT, "%.2f", Float.valueOf(damagePerBlock))), true);
        return (int)damagePerBlock;
    }

    private static int setWarningTime(CommandSourceStack source, int time) throws CommandSyntaxException {
        WorldBorder worldBorder = source.getLevel().getWorldBorder();
        if (worldBorder.getWarningTime() == time) {
            throw ERROR_SAME_WARNING_TIME.create();
        }
        worldBorder.setWarningTime(time);
        source.sendSuccess(() -> Component.translatable("commands.worldborder.warning.time.success", WorldBorderCommand.formatTicksToSeconds(time)), true);
        return time;
    }

    private static int setWarningDistance(CommandSourceStack source, int distance) throws CommandSyntaxException {
        WorldBorder worldBorder = source.getLevel().getWorldBorder();
        if (worldBorder.getWarningBlocks() == distance) {
            throw ERROR_SAME_WARNING_DISTANCE.create();
        }
        worldBorder.setWarningBlocks(distance);
        source.sendSuccess(() -> Component.translatable("commands.worldborder.warning.distance.success", distance), true);
        return distance;
    }

    private static int getSize(CommandSourceStack source) {
        double size = source.getLevel().getWorldBorder().getSize();
        source.sendSuccess(() -> Component.translatable("commands.worldborder.get", String.format(Locale.ROOT, "%.0f", size)), false);
        return Mth.floor(size + 0.5);
    }

    private static int setCenter(CommandSourceStack source, Vec2 pos) throws CommandSyntaxException {
        WorldBorder worldBorder = source.getLevel().getWorldBorder();
        if (worldBorder.getCenterX() == (double)pos.x && worldBorder.getCenterZ() == (double)pos.y) {
            throw ERROR_SAME_CENTER.create();
        }
        if (!((double)Math.abs(pos.x) > 2.9999984E7) && !((double)Math.abs(pos.y) > 2.9999984E7)) {
            worldBorder.setCenter(pos.x, pos.y);
            source.sendSuccess(() -> Component.translatable("commands.worldborder.center.success", String.format(Locale.ROOT, "%.2f", Float.valueOf(pos.x)), String.format(Locale.ROOT, "%.2f", Float.valueOf(pos.y))), true);
            return 0;
        }
        throw ERROR_TOO_FAR_OUT.create();
    }

    private static int setSize(CommandSourceStack source, double newSize, long time) throws CommandSyntaxException {
        ServerLevel level = source.getLevel();
        WorldBorder worldBorder = level.getWorldBorder();
        double size = worldBorder.getSize();
        if (size == newSize) {
            throw ERROR_SAME_SIZE.create();
        }
        if (newSize < 1.0) {
            throw ERROR_TOO_SMALL.create();
        }
        if (newSize > 5.9999968E7) {
            throw ERROR_TOO_BIG.create();
        }
        String string = String.format(Locale.ROOT, "%.1f", newSize);
        if (time > 0L) {
            worldBorder.lerpSizeBetween(size, newSize, time, level.getGameTime());
            if (newSize > size) {
                source.sendSuccess(() -> Component.translatable("commands.worldborder.set.grow", string, WorldBorderCommand.formatTicksToSeconds(time)), true);
            } else {
                source.sendSuccess(() -> Component.translatable("commands.worldborder.set.shrink", string, WorldBorderCommand.formatTicksToSeconds(time)), true);
            }
        } else {
            worldBorder.setSize(newSize);
            source.sendSuccess(() -> Component.translatable("commands.worldborder.set.immediate", string), true);
        }
        return (int)(newSize - size);
    }

    private static String formatTicksToSeconds(long time) {
        return String.format(Locale.ROOT, "%.2f", (double)time / 20.0);
    }
}

