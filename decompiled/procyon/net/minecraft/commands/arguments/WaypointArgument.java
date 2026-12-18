// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.commands.arguments;

import com.mojang.brigadier.Message;
import net.minecraft.network.chat.Component;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.world.entity.Entity;
import net.minecraft.commands.arguments.selector.EntitySelector;
import net.minecraft.world.waypoints.WaypointTransmitter;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;

public class WaypointArgument
{
    public static final SimpleCommandExceptionType ERROR_NOT_A_WAYPOINT;
    
    public static WaypointTransmitter getWaypoint(final CommandContext<CommandSourceStack> context, final String argument) throws CommandSyntaxException {
        final Entity singleEntity = context.getArgument(argument, EntitySelector.class).findSingleEntity(context.getSource());
        if (singleEntity instanceof final WaypointTransmitter waypointTransmitter) {
            return waypointTransmitter;
        }
        throw WaypointArgument.ERROR_NOT_A_WAYPOINT.create();
    }
    
    static {
        ERROR_NOT_A_WAYPOINT = new SimpleCommandExceptionType(Component.translatable("argument.waypoint.invalid"));
    }
}
