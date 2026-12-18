// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.commands;

import com.mojang.brigadier.Message;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.commands.arguments.coordinates.Vec3Argument;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.core.Holder;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.commands.arguments.ResourceArgument;
import net.minecraft.core.registries.Registries;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.arguments.ArgumentType;
import net.minecraft.commands.arguments.EntityArgument;
import java.util.function.Predicate;
import net.minecraft.commands.Commands;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;

public class DamageCommand
{
    private static final SimpleCommandExceptionType ERROR_INVULNERABLE;
    
    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher, final CommandBuildContext context) {
        dispatcher.register((LiteralArgumentBuilder<CommandSourceStack>)Commands.literal("damage").requires((Predicate<CommandSourceStack>)Commands.hasPermission(Commands.LEVEL_GAMEMASTERS)).then(Commands.argument("target", (ArgumentType<Object>)EntityArgument.entity()).then(Commands.argument("amount", (ArgumentType<Object>)FloatArgumentType.floatArg(0.0f)).executes(commandContext -> damage(commandContext.getSource(), EntityArgument.getEntity(commandContext, "target"), FloatArgumentType.getFloat(commandContext, "amount"), commandContext.getSource().getLevel().damageSources().generic())).then(Commands.argument("damageType", (ArgumentType<Object>)ResourceArgument.resource(context, (ResourceKey<? extends Registry<Object>>)Registries.DAMAGE_TYPE)).executes(context1 -> damage(context1.getSource(), EntityArgument.getEntity(context1, "target"), FloatArgumentType.getFloat(context1, "amount"), new DamageSource(ResourceArgument.getResource(context1, "damageType", Registries.DAMAGE_TYPE)))).then(Commands.literal("at").then(Commands.argument("location", (ArgumentType<Object>)Vec3Argument.vec3()).executes(context1 -> damage(context1.getSource(), EntityArgument.getEntity(context1, "target"), FloatArgumentType.getFloat(context1, "amount"), new DamageSource(ResourceArgument.getResource(context1, "damageType", Registries.DAMAGE_TYPE), Vec3Argument.getVec3(context1, "location")))))).then(Commands.literal("by").then((ArgumentBuilder<CommandSourceStack, ?>)Commands.argument("entity", (ArgumentType<Object>)EntityArgument.entity()).executes(context1 -> damage(context1.getSource(), EntityArgument.getEntity(context1, "target"), FloatArgumentType.getFloat(context1, "amount"), new DamageSource(ResourceArgument.getResource(context1, "damageType", Registries.DAMAGE_TYPE), EntityArgument.getEntity(context1, "entity")))).then(Commands.literal("from").then(Commands.argument("cause", (ArgumentType<Object>)EntityArgument.entity()).executes(context1 -> damage(context1.getSource(), EntityArgument.getEntity(context1, "target"), FloatArgumentType.getFloat(context1, "amount"), new DamageSource(ResourceArgument.getResource(context1, "damageType", Registries.DAMAGE_TYPE), EntityArgument.getEntity(context1, "entity"), EntityArgument.getEntity(context1, "cause"))))))))))));
    }
    
    private static int damage(final CommandSourceStack source, final Entity target, final float amount, final DamageSource damageType) throws CommandSyntaxException {
        if (target.hurtServer(source.getLevel(), damageType, amount)) {
            source.sendSuccess(() -> Component.translatable("commands.damage.success", amount, target.getDisplayName()), true);
            return 1;
        }
        throw DamageCommand.ERROR_INVULNERABLE.create();
    }
    
    static {
        ERROR_INVULNERABLE = new SimpleCommandExceptionType(Component.translatable("commands.damage.invulnerable"));
    }
}
