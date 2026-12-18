// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.commands;

import com.mojang.brigadier.Message;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.network.chat.Component;
import io.papermc.paper.configuration.GlobalConfiguration;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Entity;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.arguments.ArgumentType;
import net.minecraft.commands.arguments.EntityArgument;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import java.util.function.Predicate;
import net.minecraft.commands.Commands;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;

public class RideCommand
{
    private static final DynamicCommandExceptionType ERROR_NOT_RIDING;
    private static final Dynamic2CommandExceptionType ERROR_ALREADY_RIDING;
    private static final Dynamic2CommandExceptionType ERROR_MOUNT_FAILED;
    private static final SimpleCommandExceptionType ERROR_MOUNTING_PLAYER;
    private static final SimpleCommandExceptionType ERROR_MOUNTING_LOOP;
    private static final SimpleCommandExceptionType ERROR_WRONG_DIMENSION;
    
    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register((LiteralArgumentBuilder<CommandSourceStack>)Commands.literal("ride").requires((Predicate<CommandSourceStack>)Commands.hasPermission(Commands.LEVEL_GAMEMASTERS)).then(Commands.argument("target", (ArgumentType<Object>)EntityArgument.entity()).then(Commands.literal("mount").then(Commands.argument("vehicle", (ArgumentType<Object>)EntityArgument.entity()).executes(commandContext -> mount(commandContext.getSource(), EntityArgument.getEntity(commandContext, "target"), EntityArgument.getEntity(commandContext, "vehicle"))))).then(Commands.literal("dismount").executes(context -> dismount(context.getSource(), EntityArgument.getEntity(context, "target"))))));
    }
    
    private static int mount(final CommandSourceStack source, final Entity target, final Entity vehicle) throws CommandSyntaxException {
        final Entity vehicle2 = target.getVehicle();
        if (vehicle2 != null) {
            throw RideCommand.ERROR_ALREADY_RIDING.create(target.getDisplayName(), vehicle2.getDisplayName());
        }
        if (vehicle.getType() == EntityType.PLAYER && !GlobalConfiguration.get().commands.rideCommandAllowPlayerAsVehicle) {
            throw RideCommand.ERROR_MOUNTING_PLAYER.create();
        }
        if (target.getSelfAndPassengers().anyMatch(entity -> entity == vehicle)) {
            throw RideCommand.ERROR_MOUNTING_LOOP.create();
        }
        if (target.level() != vehicle.level()) {
            throw RideCommand.ERROR_WRONG_DIMENSION.create();
        }
        if (!target.startRiding(vehicle, true, true)) {
            throw RideCommand.ERROR_MOUNT_FAILED.create(target.getDisplayName(), vehicle.getDisplayName());
        }
        source.sendSuccess(() -> Component.translatable("commands.ride.mount.success", target.getDisplayName(), vehicle.getDisplayName()), true);
        return 1;
    }
    
    private static int dismount(final CommandSourceStack source, final Entity target) throws CommandSyntaxException {
        final Entity vehicle = target.getVehicle();
        if (vehicle == null) {
            throw RideCommand.ERROR_NOT_RIDING.create(target.getDisplayName());
        }
        target.stopRiding();
        source.sendSuccess(() -> Component.translatable("commands.ride.dismount.success", target.getDisplayName(), vehicle.getDisplayName()), true);
        return 1;
    }
    
    static {
        ERROR_NOT_RIDING = new DynamicCommandExceptionType(target -> Component.translatableEscape("commands.ride.not_riding", target));
        ERROR_ALREADY_RIDING = new Dynamic2CommandExceptionType((target, vehicle) -> Component.translatableEscape("commands.ride.already_riding", target, vehicle));
        ERROR_MOUNT_FAILED = new Dynamic2CommandExceptionType((target, vehicle) -> Component.translatableEscape("commands.ride.mount.failure.generic", target, vehicle));
        ERROR_MOUNTING_PLAYER = new SimpleCommandExceptionType(Component.translatable("commands.ride.mount.failure.cant_ride_players"));
        ERROR_MOUNTING_LOOP = new SimpleCommandExceptionType(Component.translatable("commands.ride.mount.failure.loop"));
        ERROR_WRONG_DIMENSION = new SimpleCommandExceptionType(Component.translatable("commands.ride.mount.failure.wrong_dimension"));
    }
}
