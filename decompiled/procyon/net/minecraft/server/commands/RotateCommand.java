// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.commands;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.world.phys.Vec2;
import net.minecraft.network.chat.Component;
import net.minecraft.commands.arguments.coordinates.Coordinates;
import net.minecraft.world.entity.Entity;
import net.minecraft.commands.arguments.coordinates.Vec3Argument;
import com.mojang.brigadier.builder.ArgumentBuilder;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.arguments.coordinates.RotationArgument;
import com.mojang.brigadier.arguments.ArgumentType;
import net.minecraft.commands.arguments.EntityArgument;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import java.util.function.Predicate;
import net.minecraft.commands.Commands;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.CommandDispatcher;

public class RotateCommand
{
    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register((LiteralArgumentBuilder<CommandSourceStack>)Commands.literal("rotate").requires((Predicate<CommandSourceStack>)Commands.hasPermission(Commands.LEVEL_GAMEMASTERS)).then(Commands.argument("target", (ArgumentType<Object>)EntityArgument.entity()).then(Commands.argument("rotation", (ArgumentType<Object>)RotationArgument.rotation()).executes(commandContext -> rotate(commandContext.getSource(), EntityArgument.getEntity(commandContext, "target"), RotationArgument.getRotation(commandContext, "rotation")))).then(Commands.literal("facing").then(Commands.literal("entity").then((ArgumentBuilder<CommandSourceStack, ?>)Commands.argument("facingEntity", (ArgumentType<Object>)EntityArgument.entity()).executes(context -> rotate(context.getSource(), EntityArgument.getEntity(context, "target"), new LookAt.LookAtEntity(EntityArgument.getEntity(context, "facingEntity"), EntityAnchorArgument.Anchor.FEET))).then(Commands.argument("facingAnchor", (ArgumentType<Object>)EntityAnchorArgument.anchor()).executes(context -> rotate(context.getSource(), EntityArgument.getEntity(context, "target"), new LookAt.LookAtEntity(EntityArgument.getEntity(context, "facingEntity"), EntityAnchorArgument.getAnchor(context, "facingAnchor"))))))).then(Commands.argument("facingLocation", (ArgumentType<Object>)Vec3Argument.vec3()).executes(context -> rotate(context.getSource(), EntityArgument.getEntity(context, "target"), new LookAt.LookAtPosition(Vec3Argument.getVec3(context, "facingLocation"))))))));
    }
    
    private static int rotate(final CommandSourceStack source, final Entity entity, final Coordinates coordinates) {
        final Vec2 rotation = coordinates.getRotation(source);
        final float f = coordinates.isYRelative() ? (rotation.y - entity.getYRot()) : rotation.y;
        final float f2 = coordinates.isXRelative() ? (rotation.x - entity.getXRot()) : rotation.x;
        entity.forceSetRotation(f, coordinates.isYRelative(), f2, coordinates.isXRelative());
        source.sendSuccess(() -> Component.translatable("commands.rotate.success", entity.getDisplayName()), true);
        return 1;
    }
    
    private static int rotate(final CommandSourceStack source, final Entity entity, final LookAt lookAt) {
        lookAt.perform(source, entity);
        source.sendSuccess(() -> Component.translatable("commands.rotate.success", entity.getDisplayName()), true);
        return 1;
    }
}
