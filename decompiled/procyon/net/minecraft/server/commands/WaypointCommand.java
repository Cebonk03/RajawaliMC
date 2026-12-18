// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.commands;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.waypoints.Waypoint;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import java.util.Set;
import net.minecraft.server.level.ServerLevel;
import java.util.Collection;
import net.minecraft.network.chat.ComponentUtils;
import java.util.function.Function;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.util.ARGB;
import java.util.HexFormat;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.waypoints.WaypointStyleAsset;
import net.minecraft.world.waypoints.WaypointTransmitter;
import net.minecraft.resources.ResourceKey;
import net.minecraft.commands.arguments.IdentifierArgument;
import net.minecraft.world.waypoints.WaypointStyleAssets;
import net.minecraft.commands.arguments.HexColorArgument;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.arguments.WaypointArgument;
import net.minecraft.commands.arguments.ColorArgument;
import com.mojang.brigadier.arguments.ArgumentType;
import net.minecraft.commands.arguments.EntityArgument;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import java.util.function.Predicate;
import net.minecraft.commands.Commands;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.CommandDispatcher;

public class WaypointCommand
{
    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher, final CommandBuildContext buildContext) {
        dispatcher.register((LiteralArgumentBuilder<CommandSourceStack>)Commands.literal("waypoint").requires((Predicate<CommandSourceStack>)Commands.hasPermission(Commands.LEVEL_GAMEMASTERS)).then(Commands.literal("list").executes(commandContext -> listWaypoints(commandContext.getSource()))).then(Commands.literal("modify").then((ArgumentBuilder<CommandSourceStack, ?>)Commands.argument("waypoint", (ArgumentType<Object>)EntityArgument.entity()).then(Commands.literal("color").then(Commands.argument("color", (ArgumentType<Object>)ColorArgument.color()).executes(context -> setWaypointColor(context.getSource(), WaypointArgument.getWaypoint(context, "waypoint"), ColorArgument.getColor(context, "color")))).then(Commands.literal("hex").then(Commands.argument("color", (ArgumentType<Object>)HexColorArgument.hexColor()).executes(context -> setWaypointColor(context.getSource(), WaypointArgument.getWaypoint(context, "waypoint"), HexColorArgument.getHexColor(context, "color"))))).then(Commands.literal("reset").executes(context -> resetWaypointColor(context.getSource(), WaypointArgument.getWaypoint(context, "waypoint"))))).then(Commands.literal("style").then(Commands.literal("reset").executes(context -> setWaypointStyle(context.getSource(), WaypointArgument.getWaypoint(context, "waypoint"), WaypointStyleAssets.DEFAULT))).then(Commands.literal("set").then(Commands.argument("style", (ArgumentType<Object>)IdentifierArgument.id()).executes(context -> setWaypointStyle(context.getSource(), WaypointArgument.getWaypoint(context, "waypoint"), ResourceKey.create(WaypointStyleAssets.ROOT_ID, IdentifierArgument.getId(context, "style"))))))))));
    }
    
    private static int setWaypointStyle(final CommandSourceStack source, final WaypointTransmitter waypoint, final ResourceKey<WaypointStyleAsset> style) {
        mutateIcon(source, waypoint, icon -> icon.style = style);
        source.sendSuccess(() -> Component.translatable("commands.waypoint.modify.style"), false);
        return 0;
    }
    
    private static int setWaypointColor(final CommandSourceStack source, final WaypointTransmitter waypoint, final ChatFormatting color) {
        mutateIcon(source, waypoint, icon -> icon.color = Optional.of(color.getColor()));
        source.sendSuccess(() -> Component.translatable("commands.waypoint.modify.color", Component.literal(color.getName()).withStyle(color)), false);
        return 0;
    }
    
    private static int setWaypointColor(final CommandSourceStack source, final WaypointTransmitter waypoint, final Integer color) {
        mutateIcon(source, waypoint, icon -> icon.color = Optional.of(color));
        source.sendSuccess(() -> Component.translatable("commands.waypoint.modify.color", Component.literal(HexFormat.of().withUpperCase().toHexDigits(ARGB.color(0, color), 6)).withColor(color)), false);
        return 0;
    }
    
    private static int resetWaypointColor(final CommandSourceStack source, final WaypointTransmitter waypoint) {
        mutateIcon(source, waypoint, icon -> icon.color = Optional.empty());
        source.sendSuccess(() -> Component.translatable("commands.waypoint.modify.color.reset"), false);
        return 0;
    }
    
    private static int listWaypoints(final CommandSourceStack source) {
        final ServerLevel level = source.getLevel();
        final Set<WaypointTransmitter> set = level.getWaypointManager().transmitters();
        final String string = level.dimension().identifier().toString();
        if (set.isEmpty()) {
            source.sendSuccess(() -> Component.translatable("commands.waypoint.list.empty", string), false);
            return 0;
        }
        final Component component = ComponentUtils.formatList(set.stream().map(waypointTransmitter -> {
            if (waypointTransmitter instanceof final LivingEntity livingEntity) {
                final BlockPos blockPos = livingEntity.blockPosition();
                return livingEntity.getFeedbackDisplayName().copy().withStyle(style -> style.withClickEvent(new ClickEvent.SuggestCommand("/execute in " + string + " run tp @s " + blockPos.getX() + " " + blockPos.getY() + " " + blockPos.getZ())).withHoverEvent(new HoverEvent.ShowText(Component.translatable("chat.coordinates.tooltip"))).withColor(waypointTransmitter.waypointIcon().color.orElse(-1)));
            }
            else {
                return Component.literal(waypointTransmitter.toString());
            }
        }).toList(), (Function<Object, Component>)Function.identity());
        source.sendSuccess(() -> Component.translatable("commands.waypoint.list.success", set.size(), string, component), false);
        return set.size();
    }
    
    private static void mutateIcon(final CommandSourceStack source, final WaypointTransmitter waypoint, final Consumer<Waypoint.Icon> mutator) {
        ServerLevel level2;
        if (waypoint instanceof final LivingEntity livingEntity) {
            level2 = (ServerLevel)livingEntity.level();
        }
        else {
            level2 = source.getLevel();
        }
        final ServerLevel level = level2;
        level.getWaypointManager().untrackWaypoint(waypoint);
        mutator.accept(waypoint.waypointIcon());
        level.getWaypointManager().trackWaypoint(waypoint);
    }
}
