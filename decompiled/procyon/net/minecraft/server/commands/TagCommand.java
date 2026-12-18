// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.commands;

import com.mojang.brigadier.Message;
import java.util.concurrent.CompletableFuture;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import net.minecraft.network.chat.ComponentUtils;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.network.chat.Component;
import java.util.Iterator;
import java.util.Set;
import com.google.common.collect.Sets;
import net.minecraft.world.entity.Entity;
import java.util.Collection;
import net.minecraft.commands.SharedSuggestionProvider;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.arguments.ArgumentType;
import net.minecraft.commands.arguments.EntityArgument;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.builder.ArgumentBuilder;
import java.util.function.Predicate;
import net.minecraft.commands.Commands;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;

public class TagCommand
{
    private static final SimpleCommandExceptionType ERROR_ADD_FAILED;
    private static final SimpleCommandExceptionType ERROR_REMOVE_FAILED;
    
    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register((LiteralArgumentBuilder<CommandSourceStack>)Commands.literal("tag").requires((Predicate<CommandSourceStack>)Commands.hasPermission(Commands.LEVEL_GAMEMASTERS)).then(Commands.argument("targets", (ArgumentType<Object>)EntityArgument.entities()).then(Commands.literal("add").then(Commands.argument("name", (ArgumentType<Object>)StringArgumentType.word()).executes(commandContext -> addTag(commandContext.getSource(), EntityArgument.getEntities(commandContext, "targets"), StringArgumentType.getString(commandContext, "name"))))).then(Commands.literal("remove").then(Commands.argument("name", (ArgumentType<Object>)StringArgumentType.word()).suggests((commandContext, suggestionsBuilder) -> SharedSuggestionProvider.suggest(getTags(EntityArgument.getEntities(commandContext, "targets")), suggestionsBuilder)).executes(commandContext -> removeTag(commandContext.getSource(), EntityArgument.getEntities(commandContext, "targets"), StringArgumentType.getString(commandContext, "name"))))).then(Commands.literal("list").executes(context -> listTags(context.getSource(), EntityArgument.getEntities(context, "targets"))))));
    }
    
    private static Collection<String> getTags(final Collection<? extends Entity> entities) {
        final Set<String> set = (Set<String>)Sets.newHashSet();
        for (final Entity entity : entities) {
            set.addAll(entity.getTags());
        }
        return set;
    }
    
    private static int addTag(final CommandSourceStack source, final Collection<? extends Entity> entities, final String tagName) throws CommandSyntaxException {
        int i = 0;
        for (final Entity entity : entities) {
            if (entity.addTag(tagName)) {
                ++i;
            }
        }
        if (i == 0) {
            throw TagCommand.ERROR_ADD_FAILED.create();
        }
        if (entities.size() == 1) {
            source.sendSuccess(() -> Component.translatable("commands.tag.add.success.single", tagName, entities.iterator().next().getDisplayName()), true);
        }
        else {
            source.sendSuccess(() -> Component.translatable("commands.tag.add.success.multiple", tagName, entities.size()), true);
        }
        return i;
    }
    
    private static int removeTag(final CommandSourceStack source, final Collection<? extends Entity> entities, final String tagName) throws CommandSyntaxException {
        int i = 0;
        for (final Entity entity : entities) {
            if (entity.removeTag(tagName)) {
                ++i;
            }
        }
        if (i == 0) {
            throw TagCommand.ERROR_REMOVE_FAILED.create();
        }
        if (entities.size() == 1) {
            source.sendSuccess(() -> Component.translatable("commands.tag.remove.success.single", tagName, entities.iterator().next().getDisplayName()), true);
        }
        else {
            source.sendSuccess(() -> Component.translatable("commands.tag.remove.success.multiple", tagName, entities.size()), true);
        }
        return i;
    }
    
    private static int listTags(final CommandSourceStack source, final Collection<? extends Entity> entities) {
        final Set<String> set = (Set<String>)Sets.newHashSet();
        for (final Entity entity : entities) {
            set.addAll(entity.getTags());
        }
        if (entities.size() == 1) {
            final Entity entity2 = (Entity)entities.iterator().next();
            if (set.isEmpty()) {
                source.sendSuccess(() -> Component.translatable("commands.tag.list.single.empty", entity1.getDisplayName()), false);
            }
            else {
                source.sendSuccess(() -> Component.translatable("commands.tag.list.single.success", entity1.getDisplayName(), set.size(), ComponentUtils.formatList(set)), false);
            }
        }
        else if (set.isEmpty()) {
            source.sendSuccess(() -> Component.translatable("commands.tag.list.multiple.empty", entities.size()), false);
        }
        else {
            source.sendSuccess(() -> Component.translatable("commands.tag.list.multiple.success", entities.size(), set.size(), ComponentUtils.formatList(set)), false);
        }
        return set.size();
    }
    
    static {
        ERROR_ADD_FAILED = new SimpleCommandExceptionType(Component.translatable("commands.tag.add.failed"));
        ERROR_REMOVE_FAILED = new SimpleCommandExceptionType(Component.translatable("commands.tag.remove.failed"));
    }
}
