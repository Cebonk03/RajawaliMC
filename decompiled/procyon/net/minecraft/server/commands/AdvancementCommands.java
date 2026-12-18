// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.commands;

import net.minecraft.advancements.AdvancementProgress;
import com.mojang.brigadier.Message;
import java.util.concurrent.CompletableFuture;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import net.minecraft.advancements.AdvancementNode;
import net.minecraft.advancements.AdvancementTree;
import java.util.ArrayList;
import java.util.List;
import java.util.Iterator;
import net.minecraft.network.chat.Component;
import net.minecraft.advancements.Advancement;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.commands.SharedSuggestionProvider;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.advancements.AdvancementHolder;
import java.util.Collection;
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
import com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;

public class AdvancementCommands
{
    private static final DynamicCommandExceptionType ERROR_NO_ACTION_PERFORMED;
    private static final Dynamic2CommandExceptionType ERROR_CRITERION_NOT_FOUND;
    
    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register((LiteralArgumentBuilder<CommandSourceStack>)Commands.literal("advancement").requires((Predicate<CommandSourceStack>)Commands.hasPermission(Commands.LEVEL_GAMEMASTERS)).then(Commands.literal("grant").then((ArgumentBuilder<CommandSourceStack, ?>)Commands.argument("targets", (ArgumentType<Object>)EntityArgument.players()).then(Commands.literal("only").then((ArgumentBuilder<CommandSourceStack, ?>)Commands.argument("advancement", (ArgumentType<Object>)ResourceKeyArgument.key((ResourceKey<? extends Registry<Object>>)Registries.ADVANCEMENT)).executes(commandContext -> perform(commandContext.getSource(), EntityArgument.getPlayers(commandContext, "targets"), Action.GRANT, getAdvancements(commandContext, ResourceKeyArgument.getAdvancement(commandContext, "advancement"), Mode.ONLY))).then(Commands.argument("criterion", (ArgumentType<Object>)StringArgumentType.greedyString()).suggests((commandContext, suggestionsBuilder) -> SharedSuggestionProvider.suggest(ResourceKeyArgument.getAdvancement(commandContext, "advancement").value().criteria().keySet(), suggestionsBuilder)).executes(context -> performCriterion(context.getSource(), EntityArgument.getPlayers(context, "targets"), Action.GRANT, ResourceKeyArgument.getAdvancement(context, "advancement"), StringArgumentType.getString(context, "criterion")))))).then(Commands.literal("from").then(Commands.argument("advancement", (ArgumentType<Object>)ResourceKeyArgument.key((ResourceKey<? extends Registry<Object>>)Registries.ADVANCEMENT)).executes(context -> perform(context.getSource(), EntityArgument.getPlayers(context, "targets"), Action.GRANT, getAdvancements(context, ResourceKeyArgument.getAdvancement(context, "advancement"), Mode.FROM))))).then(Commands.literal("until").then(Commands.argument("advancement", (ArgumentType<Object>)ResourceKeyArgument.key((ResourceKey<? extends Registry<Object>>)Registries.ADVANCEMENT)).executes(context -> perform(context.getSource(), EntityArgument.getPlayers(context, "targets"), Action.GRANT, getAdvancements(context, ResourceKeyArgument.getAdvancement(context, "advancement"), Mode.UNTIL))))).then(Commands.literal("through").then(Commands.argument("advancement", (ArgumentType<Object>)ResourceKeyArgument.key((ResourceKey<? extends Registry<Object>>)Registries.ADVANCEMENT)).executes(context -> perform(context.getSource(), EntityArgument.getPlayers(context, "targets"), Action.GRANT, getAdvancements(context, ResourceKeyArgument.getAdvancement(context, "advancement"), Mode.THROUGH))))).then(Commands.literal("everything").executes(context -> perform(context.getSource(), EntityArgument.getPlayers(context, "targets"), Action.GRANT, context.getSource().getServer().getAdvancements().getAllAdvancements(), false))))).then(Commands.literal("revoke").then((ArgumentBuilder<CommandSourceStack, ?>)Commands.argument("targets", (ArgumentType<Object>)EntityArgument.players()).then(Commands.literal("only").then((ArgumentBuilder<CommandSourceStack, ?>)Commands.argument("advancement", (ArgumentType<Object>)ResourceKeyArgument.key((ResourceKey<? extends Registry<Object>>)Registries.ADVANCEMENT)).executes(context -> perform(context.getSource(), EntityArgument.getPlayers(context, "targets"), Action.REVOKE, getAdvancements(context, ResourceKeyArgument.getAdvancement(context, "advancement"), Mode.ONLY))).then(Commands.argument("criterion", (ArgumentType<Object>)StringArgumentType.greedyString()).suggests((commandContext, suggestionsBuilder) -> SharedSuggestionProvider.suggest(ResourceKeyArgument.getAdvancement(commandContext, "advancement").value().criteria().keySet(), suggestionsBuilder)).executes(context -> performCriterion(context.getSource(), EntityArgument.getPlayers(context, "targets"), Action.REVOKE, ResourceKeyArgument.getAdvancement(context, "advancement"), StringArgumentType.getString(context, "criterion")))))).then(Commands.literal("from").then(Commands.argument("advancement", (ArgumentType<Object>)ResourceKeyArgument.key((ResourceKey<? extends Registry<Object>>)Registries.ADVANCEMENT)).executes(context -> perform(context.getSource(), EntityArgument.getPlayers(context, "targets"), Action.REVOKE, getAdvancements(context, ResourceKeyArgument.getAdvancement(context, "advancement"), Mode.FROM))))).then(Commands.literal("until").then(Commands.argument("advancement", (ArgumentType<Object>)ResourceKeyArgument.key((ResourceKey<? extends Registry<Object>>)Registries.ADVANCEMENT)).executes(context -> perform(context.getSource(), EntityArgument.getPlayers(context, "targets"), Action.REVOKE, getAdvancements(context, ResourceKeyArgument.getAdvancement(context, "advancement"), Mode.UNTIL))))).then(Commands.literal("through").then(Commands.argument("advancement", (ArgumentType<Object>)ResourceKeyArgument.key((ResourceKey<? extends Registry<Object>>)Registries.ADVANCEMENT)).executes(context -> perform(context.getSource(), EntityArgument.getPlayers(context, "targets"), Action.REVOKE, getAdvancements(context, ResourceKeyArgument.getAdvancement(context, "advancement"), Mode.THROUGH))))).then(Commands.literal("everything").executes(context -> perform(context.getSource(), EntityArgument.getPlayers(context, "targets"), Action.REVOKE, context.getSource().getServer().getAdvancements().getAllAdvancements()))))));
    }
    
    private static int perform(final CommandSourceStack source, final Collection<ServerPlayer> targets, final Action action, final Collection<AdvancementHolder> advancements) throws CommandSyntaxException {
        return perform(source, targets, action, advancements, true);
    }
    
    private static int perform(final CommandSourceStack source, final Collection<ServerPlayer> targets, final Action action, final Collection<AdvancementHolder> advancements, final boolean grantEverything) throws CommandSyntaxException {
        int i = 0;
        for (final ServerPlayer serverPlayer : targets) {
            i += action.perform(serverPlayer, advancements, grantEverything);
        }
        if (i != 0) {
            if (advancements.size() == 1) {
                if (targets.size() == 1) {
                    source.sendSuccess(() -> Component.translatable(action.getKey() + ".one.to.one.success", Advancement.name(advancements.iterator().next()), targets.iterator().next().getDisplayName()), true);
                }
                else {
                    source.sendSuccess(() -> Component.translatable(action.getKey() + ".one.to.many.success", Advancement.name(advancements.iterator().next()), targets.size()), true);
                }
            }
            else if (targets.size() == 1) {
                source.sendSuccess(() -> Component.translatable(action.getKey() + ".many.to.one.success", advancements.size(), targets.iterator().next().getDisplayName()), true);
            }
            else {
                source.sendSuccess(() -> Component.translatable(action.getKey() + ".many.to.many.success", advancements.size(), targets.size()), true);
            }
            return i;
        }
        if (advancements.size() == 1) {
            if (targets.size() == 1) {
                throw AdvancementCommands.ERROR_NO_ACTION_PERFORMED.create(Component.translatable(action.getKey() + ".one.to.one.failure", Advancement.name(advancements.iterator().next()), targets.iterator().next().getDisplayName()));
            }
            throw AdvancementCommands.ERROR_NO_ACTION_PERFORMED.create(Component.translatable(action.getKey() + ".one.to.many.failure", Advancement.name(advancements.iterator().next()), targets.size()));
        }
        else {
            if (targets.size() == 1) {
                throw AdvancementCommands.ERROR_NO_ACTION_PERFORMED.create(Component.translatable(action.getKey() + ".many.to.one.failure", advancements.size(), targets.iterator().next().getDisplayName()));
            }
            throw AdvancementCommands.ERROR_NO_ACTION_PERFORMED.create(Component.translatable(action.getKey() + ".many.to.many.failure", advancements.size(), targets.size()));
        }
    }
    
    private static int performCriterion(final CommandSourceStack source, final Collection<ServerPlayer> targets, final Action action, final AdvancementHolder advancement, final String criterionName) throws CommandSyntaxException {
        int i = 0;
        final Advancement advancement2 = advancement.value();
        if (!advancement2.criteria().containsKey(criterionName)) {
            throw AdvancementCommands.ERROR_CRITERION_NOT_FOUND.create(Advancement.name(advancement), criterionName);
        }
        for (final ServerPlayer serverPlayer : targets) {
            if (action.performCriterion(serverPlayer, advancement, criterionName)) {
                ++i;
            }
        }
        if (i != 0) {
            if (targets.size() == 1) {
                source.sendSuccess(() -> Component.translatable(action.getKey() + ".criterion.to.one.success", criterionName, Advancement.name(advancement), targets.iterator().next().getDisplayName()), true);
            }
            else {
                source.sendSuccess(() -> Component.translatable(action.getKey() + ".criterion.to.many.success", criterionName, Advancement.name(advancement), targets.size()), true);
            }
            return i;
        }
        if (targets.size() == 1) {
            throw AdvancementCommands.ERROR_NO_ACTION_PERFORMED.create(Component.translatable(action.getKey() + ".criterion.to.one.failure", criterionName, Advancement.name(advancement), targets.iterator().next().getDisplayName()));
        }
        throw AdvancementCommands.ERROR_NO_ACTION_PERFORMED.create(Component.translatable(action.getKey() + ".criterion.to.many.failure", criterionName, Advancement.name(advancement), targets.size()));
    }
    
    private static List<AdvancementHolder> getAdvancements(final CommandContext<CommandSourceStack> context, final AdvancementHolder advancement, final Mode mode) {
        final AdvancementTree advancementTree = context.getSource().getServer().getAdvancements().tree();
        final AdvancementNode advancementNode = advancementTree.get(advancement);
        if (advancementNode == null) {
            return List.of(advancement);
        }
        final List<AdvancementHolder> list = new ArrayList<AdvancementHolder>();
        if (mode.parents) {
            for (AdvancementNode advancementNode2 = advancementNode.parent(); advancementNode2 != null; advancementNode2 = advancementNode2.parent()) {
                list.add(advancementNode2.holder());
            }
        }
        list.add(advancement);
        if (mode.children) {
            addChildren(advancementNode, list);
        }
        return list;
    }
    
    private static void addChildren(final AdvancementNode node, final List<AdvancementHolder> output) {
        for (final AdvancementNode advancementNode : node.children()) {
            output.add(advancementNode.holder());
            addChildren(advancementNode, output);
        }
    }
    
    static {
        ERROR_NO_ACTION_PERFORMED = new DynamicCommandExceptionType(object -> object);
        ERROR_CRITERION_NOT_FOUND = new Dynamic2CommandExceptionType((criteriaName, criterion) -> Component.translatableEscape("commands.advancement.criterionNotFound", criteriaName, criterion));
    }
    
    enum Action permits AdvancementCommands$Action$1, AdvancementCommands$Action$2
    {
        GRANT("grant") {
            @Override
            protected boolean perform(final ServerPlayer player, final AdvancementHolder advancement) {
                final AdvancementProgress orStartProgress = player.getAdvancements().getOrStartProgress(advancement);
                if (orStartProgress.isDone()) {
                    return false;
                }
                for (final String string : orStartProgress.getRemainingCriteria()) {
                    player.getAdvancements().award(advancement, string);
                }
                return true;
            }
            
            @Override
            protected boolean performCriterion(final ServerPlayer player, final AdvancementHolder advancement, final String criterionName) {
                return player.getAdvancements().award(advancement, criterionName);
            }
        }, 
        REVOKE("revoke") {
            @Override
            protected boolean perform(final ServerPlayer player, final AdvancementHolder advancement) {
                final AdvancementProgress orStartProgress = player.getAdvancements().getOrStartProgress(advancement);
                if (!orStartProgress.hasProgress()) {
                    return false;
                }
                for (final String string : orStartProgress.getCompletedCriteria()) {
                    player.getAdvancements().revoke(advancement, string);
                }
                return true;
            }
            
            @Override
            protected boolean performCriterion(final ServerPlayer player, final AdvancementHolder advancement, final String criterionName) {
                return player.getAdvancements().revoke(advancement, criterionName);
            }
        };
        
        private final String key;
        
        private Action(final String key) {
            this.key = "commands.advancement." + key;
        }
        
        public int perform(final ServerPlayer player, final Iterable<AdvancementHolder> advancements, final boolean grantEverything) {
            int i = 0;
            if (!grantEverything) {
                player.getAdvancements().flushDirty(player, true);
            }
            for (final AdvancementHolder advancementHolder : advancements) {
                if (this.perform(player, advancementHolder)) {
                    ++i;
                }
            }
            if (!grantEverything) {
                player.getAdvancements().flushDirty(player, false);
            }
            return i;
        }
        
        protected abstract boolean perform(final ServerPlayer p0, final AdvancementHolder p1);
        
        protected abstract boolean performCriterion(final ServerPlayer p0, final AdvancementHolder p1, final String p2);
        
        protected String getKey() {
            return this.key;
        }
    }
    
    enum Mode
    {
        ONLY(false, false), 
        THROUGH(true, true), 
        FROM(false, true), 
        UNTIL(true, false), 
        EVERYTHING(true, true);
        
        final boolean parents;
        final boolean children;
        
        private Mode(final boolean parents, final boolean children) {
            this.parents = parents;
            this.children = children;
        }
    }
}
