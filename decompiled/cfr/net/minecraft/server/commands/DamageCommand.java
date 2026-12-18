/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.ResourceArgument;
import net.minecraft.commands.arguments.coordinates.Vec3Argument;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;

public class DamageCommand {
    private static final SimpleCommandExceptionType ERROR_INVULNERABLE = new SimpleCommandExceptionType(Component.translatable("commands.damage.invulnerable"));
    private static transient /* synthetic */ String zatNBEfXTd = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext context) {
        dispatcher.register((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("damage").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))).then(Commands.argument("target", EntityArgument.entity()).then((ArgumentBuilder<CommandSourceStack, ?>)((RequiredArgumentBuilder)Commands.argument("amount", FloatArgumentType.floatArg(0.0f)).executes(commandContext -> DamageCommand.damage((CommandSourceStack)commandContext.getSource(), EntityArgument.getEntity(commandContext, "target"), FloatArgumentType.getFloat(commandContext, "amount"), ((CommandSourceStack)commandContext.getSource()).getLevel().damageSources().generic()))).then(((RequiredArgumentBuilder)((RequiredArgumentBuilder)Commands.argument("damageType", ResourceArgument.resource(context, Registries.DAMAGE_TYPE)).executes(context1 -> DamageCommand.damage((CommandSourceStack)context1.getSource(), EntityArgument.getEntity(context1, "target"), FloatArgumentType.getFloat(context1, "amount"), new DamageSource(ResourceArgument.getResource(context1, "damageType", Registries.DAMAGE_TYPE))))).then(Commands.literal("at").then((ArgumentBuilder<CommandSourceStack, ?>)Commands.argument("location", Vec3Argument.vec3()).executes(context1 -> DamageCommand.damage((CommandSourceStack)context1.getSource(), EntityArgument.getEntity(context1, "target"), FloatArgumentType.getFloat(context1, "amount"), new DamageSource(ResourceArgument.getResource(context1, "damageType", Registries.DAMAGE_TYPE), Vec3Argument.getVec3(context1, "location"))))))).then(Commands.literal("by").then((ArgumentBuilder<CommandSourceStack, ?>)((RequiredArgumentBuilder)Commands.argument("entity", EntityArgument.entity()).executes(context1 -> DamageCommand.damage((CommandSourceStack)context1.getSource(), EntityArgument.getEntity(context1, "target"), FloatArgumentType.getFloat(context1, "amount"), new DamageSource(ResourceArgument.getResource(context1, "damageType", Registries.DAMAGE_TYPE), EntityArgument.getEntity(context1, "entity"))))).then(Commands.literal("from").then((ArgumentBuilder<CommandSourceStack, ?>)Commands.argument("cause", EntityArgument.entity()).executes(context1 -> DamageCommand.damage((CommandSourceStack)context1.getSource(), EntityArgument.getEntity(context1, "target"), FloatArgumentType.getFloat(context1, "amount"), new DamageSource(ResourceArgument.getResource(context1, "damageType", Registries.DAMAGE_TYPE), EntityArgument.getEntity(context1, "entity"), EntityArgument.getEntity(context1, "cause"))))))))))));
    }

    private static int damage(CommandSourceStack source, Entity target, float amount, DamageSource damageType) throws CommandSyntaxException {
        if (target.hurtServer(source.getLevel(), damageType, amount)) {
            source.sendSuccess(() -> Component.translatable("commands.damage.success", Float.valueOf(amount), target.getDisplayName()), true);
            return 1;
        }
        throw ERROR_INVULNERABLE.create();
    }
}

