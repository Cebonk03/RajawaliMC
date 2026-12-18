// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.commands;

import com.mojang.brigadier.Message;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Iterator;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.crafting.RecipeHolder;
import java.util.Collection;
import java.util.Collections;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.commands.arguments.ResourceKeyArgument;
import net.minecraft.core.registries.Registries;
import com.mojang.brigadier.arguments.ArgumentType;
import net.minecraft.commands.arguments.EntityArgument;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import java.util.function.Predicate;
import net.minecraft.commands.Commands;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;

public class RecipeCommand
{
    private static final SimpleCommandExceptionType ERROR_GIVE_FAILED;
    private static final SimpleCommandExceptionType ERROR_TAKE_FAILED;
    
    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register((LiteralArgumentBuilder<CommandSourceStack>)Commands.literal("recipe").requires((Predicate<CommandSourceStack>)Commands.hasPermission(Commands.LEVEL_GAMEMASTERS)).then(Commands.literal("give").then((ArgumentBuilder<CommandSourceStack, ?>)Commands.argument("targets", (ArgumentType<Object>)EntityArgument.players()).then(Commands.argument("recipe", (ArgumentType<Object>)ResourceKeyArgument.key((ResourceKey<? extends Registry<Object>>)Registries.RECIPE)).executes(commandContext -> giveRecipes(commandContext.getSource(), EntityArgument.getPlayers(commandContext, "targets"), Collections.singleton(ResourceKeyArgument.getRecipe(commandContext, "recipe"))))).then(Commands.literal("*").executes(context -> giveRecipes(context.getSource(), EntityArgument.getPlayers(context, "targets"), context.getSource().getServer().getRecipeManager().getRecipes()))))).then(Commands.literal("take").then((ArgumentBuilder<CommandSourceStack, ?>)Commands.argument("targets", (ArgumentType<Object>)EntityArgument.players()).then(Commands.argument("recipe", (ArgumentType<Object>)ResourceKeyArgument.key((ResourceKey<? extends Registry<Object>>)Registries.RECIPE)).executes(context -> takeRecipes(context.getSource(), EntityArgument.getPlayers(context, "targets"), Collections.singleton(ResourceKeyArgument.getRecipe(context, "recipe"))))).then(Commands.literal("*").executes(context -> takeRecipes(context.getSource(), EntityArgument.getPlayers(context, "targets"), context.getSource().getServer().getRecipeManager().getRecipes()))))));
    }
    
    private static int giveRecipes(final CommandSourceStack source, final Collection<ServerPlayer> targets, final Collection<RecipeHolder<?>> recipes) throws CommandSyntaxException {
        int i = 0;
        for (final ServerPlayer serverPlayer : targets) {
            i += serverPlayer.awardRecipes(recipes);
        }
        if (i == 0) {
            throw RecipeCommand.ERROR_GIVE_FAILED.create();
        }
        if (targets.size() == 1) {
            source.sendSuccess(() -> Component.translatable("commands.recipe.give.success.single", recipes.size(), targets.iterator().next().getDisplayName()), true);
        }
        else {
            source.sendSuccess(() -> Component.translatable("commands.recipe.give.success.multiple", recipes.size(), targets.size()), true);
        }
        return i;
    }
    
    private static int takeRecipes(final CommandSourceStack source, final Collection<ServerPlayer> targets, final Collection<RecipeHolder<?>> recipes) throws CommandSyntaxException {
        int i = 0;
        for (final ServerPlayer serverPlayer : targets) {
            i += serverPlayer.resetRecipes(recipes);
        }
        if (i == 0) {
            throw RecipeCommand.ERROR_TAKE_FAILED.create();
        }
        if (targets.size() == 1) {
            source.sendSuccess(() -> Component.translatable("commands.recipe.take.success.single", recipes.size(), targets.iterator().next().getDisplayName()), true);
        }
        else {
            source.sendSuccess(() -> Component.translatable("commands.recipe.take.success.multiple", recipes.size(), targets.size()), true);
        }
        return i;
    }
    
    static {
        ERROR_GIVE_FAILED = new SimpleCommandExceptionType(Component.translatable("commands.recipe.give.failed"));
        ERROR_TAKE_FAILED = new SimpleCommandExceptionType(Component.translatable("commands.recipe.take.failed"));
    }
}
