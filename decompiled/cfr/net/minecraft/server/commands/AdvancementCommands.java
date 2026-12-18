/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementNode;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.advancements.AdvancementTree;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.ResourceKeyArgument;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public class AdvancementCommands {
    private static final DynamicCommandExceptionType ERROR_NO_ACTION_PERFORMED = new DynamicCommandExceptionType(object -> (Component)object);
    private static final Dynamic2CommandExceptionType ERROR_CRITERION_NOT_FOUND = new Dynamic2CommandExceptionType((criteriaName, criterion) -> Component.translatableEscape("commands.advancement.criterionNotFound", criteriaName, criterion));
    private static transient /* synthetic */ String keeBUoKcEV = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("advancement").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))).then(Commands.literal("grant").then((ArgumentBuilder<CommandSourceStack, ?>)((RequiredArgumentBuilder)((RequiredArgumentBuilder)((RequiredArgumentBuilder)((RequiredArgumentBuilder)Commands.argument("targets", EntityArgument.players()).then((ArgumentBuilder<CommandSourceStack, ?>)Commands.literal("only").then((ArgumentBuilder<CommandSourceStack, ?>)((RequiredArgumentBuilder)Commands.argument("advancement", ResourceKeyArgument.key(Registries.ADVANCEMENT)).executes(commandContext -> AdvancementCommands.perform((CommandSourceStack)commandContext.getSource(), EntityArgument.getPlayers(commandContext, "targets"), Action.GRANT, AdvancementCommands.getAdvancements(commandContext, ResourceKeyArgument.getAdvancement(commandContext, "advancement"), Mode.ONLY)))).then(Commands.argument("criterion", StringArgumentType.greedyString()).suggests((commandContext, suggestionsBuilder) -> SharedSuggestionProvider.suggest(ResourceKeyArgument.getAdvancement(commandContext, "advancement").value().criteria().keySet(), suggestionsBuilder)).executes(context -> AdvancementCommands.performCriterion((CommandSourceStack)context.getSource(), EntityArgument.getPlayers(context, "targets"), Action.GRANT, ResourceKeyArgument.getAdvancement(context, "advancement"), StringArgumentType.getString(context, "criterion"))))))).then(Commands.literal("from").then((ArgumentBuilder<CommandSourceStack, ?>)Commands.argument("advancement", ResourceKeyArgument.key(Registries.ADVANCEMENT)).executes(context -> AdvancementCommands.perform((CommandSourceStack)context.getSource(), EntityArgument.getPlayers(context, "targets"), Action.GRANT, AdvancementCommands.getAdvancements(context, ResourceKeyArgument.getAdvancement(context, "advancement"), Mode.FROM)))))).then(Commands.literal("until").then((ArgumentBuilder<CommandSourceStack, ?>)Commands.argument("advancement", ResourceKeyArgument.key(Registries.ADVANCEMENT)).executes(context -> AdvancementCommands.perform((CommandSourceStack)context.getSource(), EntityArgument.getPlayers(context, "targets"), Action.GRANT, AdvancementCommands.getAdvancements(context, ResourceKeyArgument.getAdvancement(context, "advancement"), Mode.UNTIL)))))).then(Commands.literal("through").then((ArgumentBuilder<CommandSourceStack, ?>)Commands.argument("advancement", ResourceKeyArgument.key(Registries.ADVANCEMENT)).executes(context -> AdvancementCommands.perform((CommandSourceStack)context.getSource(), EntityArgument.getPlayers(context, "targets"), Action.GRANT, AdvancementCommands.getAdvancements(context, ResourceKeyArgument.getAdvancement(context, "advancement"), Mode.THROUGH)))))).then(Commands.literal("everything").executes(context -> AdvancementCommands.perform((CommandSourceStack)context.getSource(), EntityArgument.getPlayers(context, "targets"), Action.GRANT, ((CommandSourceStack)context.getSource()).getServer().getAdvancements().getAllAdvancements(), false)))))).then(Commands.literal("revoke").then((ArgumentBuilder<CommandSourceStack, ?>)((RequiredArgumentBuilder)((RequiredArgumentBuilder)((RequiredArgumentBuilder)((RequiredArgumentBuilder)Commands.argument("targets", EntityArgument.players()).then((ArgumentBuilder<CommandSourceStack, ?>)Commands.literal("only").then((ArgumentBuilder<CommandSourceStack, ?>)((RequiredArgumentBuilder)Commands.argument("advancement", ResourceKeyArgument.key(Registries.ADVANCEMENT)).executes(context -> AdvancementCommands.perform((CommandSourceStack)context.getSource(), EntityArgument.getPlayers(context, "targets"), Action.REVOKE, AdvancementCommands.getAdvancements(context, ResourceKeyArgument.getAdvancement(context, "advancement"), Mode.ONLY)))).then(Commands.argument("criterion", StringArgumentType.greedyString()).suggests((commandContext, suggestionsBuilder) -> SharedSuggestionProvider.suggest(ResourceKeyArgument.getAdvancement(commandContext, "advancement").value().criteria().keySet(), suggestionsBuilder)).executes(context -> AdvancementCommands.performCriterion((CommandSourceStack)context.getSource(), EntityArgument.getPlayers(context, "targets"), Action.REVOKE, ResourceKeyArgument.getAdvancement(context, "advancement"), StringArgumentType.getString(context, "criterion"))))))).then(Commands.literal("from").then((ArgumentBuilder<CommandSourceStack, ?>)Commands.argument("advancement", ResourceKeyArgument.key(Registries.ADVANCEMENT)).executes(context -> AdvancementCommands.perform((CommandSourceStack)context.getSource(), EntityArgument.getPlayers(context, "targets"), Action.REVOKE, AdvancementCommands.getAdvancements(context, ResourceKeyArgument.getAdvancement(context, "advancement"), Mode.FROM)))))).then(Commands.literal("until").then((ArgumentBuilder<CommandSourceStack, ?>)Commands.argument("advancement", ResourceKeyArgument.key(Registries.ADVANCEMENT)).executes(context -> AdvancementCommands.perform((CommandSourceStack)context.getSource(), EntityArgument.getPlayers(context, "targets"), Action.REVOKE, AdvancementCommands.getAdvancements(context, ResourceKeyArgument.getAdvancement(context, "advancement"), Mode.UNTIL)))))).then(Commands.literal("through").then((ArgumentBuilder<CommandSourceStack, ?>)Commands.argument("advancement", ResourceKeyArgument.key(Registries.ADVANCEMENT)).executes(context -> AdvancementCommands.perform((CommandSourceStack)context.getSource(), EntityArgument.getPlayers(context, "targets"), Action.REVOKE, AdvancementCommands.getAdvancements(context, ResourceKeyArgument.getAdvancement(context, "advancement"), Mode.THROUGH)))))).then(Commands.literal("everything").executes(context -> AdvancementCommands.perform((CommandSourceStack)context.getSource(), EntityArgument.getPlayers(context, "targets"), Action.REVOKE, ((CommandSourceStack)context.getSource()).getServer().getAdvancements().getAllAdvancements()))))));
    }

    private static int perform(CommandSourceStack source, Collection<ServerPlayer> targets, Action action, Collection<AdvancementHolder> advancements) throws CommandSyntaxException {
        return AdvancementCommands.perform(source, targets, action, advancements, true);
    }

    private static int perform(CommandSourceStack source, Collection<ServerPlayer> targets, Action action, Collection<AdvancementHolder> advancements, boolean grantEverything) throws CommandSyntaxException {
        int i = 0;
        for (ServerPlayer serverPlayer : targets) {
            i += action.perform(serverPlayer, advancements, grantEverything);
        }
        if (i == 0) {
            if (advancements.size() == 1) {
                if (targets.size() == 1) {
                    throw ERROR_NO_ACTION_PERFORMED.create(Component.translatable(action.getKey() + ".one.to.one.failure", Advancement.name(advancements.iterator().next()), targets.iterator().next().getDisplayName()));
                }
                throw ERROR_NO_ACTION_PERFORMED.create(Component.translatable(action.getKey() + ".one.to.many.failure", Advancement.name(advancements.iterator().next()), targets.size()));
            }
            if (targets.size() == 1) {
                throw ERROR_NO_ACTION_PERFORMED.create(Component.translatable(action.getKey() + ".many.to.one.failure", advancements.size(), targets.iterator().next().getDisplayName()));
            }
            throw ERROR_NO_ACTION_PERFORMED.create(Component.translatable(action.getKey() + ".many.to.many.failure", advancements.size(), targets.size()));
        }
        if (advancements.size() == 1) {
            if (targets.size() == 1) {
                source.sendSuccess(() -> Component.translatable(action.getKey() + ".one.to.one.success", Advancement.name((AdvancementHolder)advancements.iterator().next()), ((ServerPlayer)targets.iterator().next()).getDisplayName()), true);
            } else {
                source.sendSuccess(() -> Component.translatable(action.getKey() + ".one.to.many.success", Advancement.name((AdvancementHolder)advancements.iterator().next()), targets.size()), true);
            }
        } else if (targets.size() == 1) {
            source.sendSuccess(() -> Component.translatable(action.getKey() + ".many.to.one.success", advancements.size(), ((ServerPlayer)targets.iterator().next()).getDisplayName()), true);
        } else {
            source.sendSuccess(() -> Component.translatable(action.getKey() + ".many.to.many.success", advancements.size(), targets.size()), true);
        }
        return i;
    }

    private static int performCriterion(CommandSourceStack source, Collection<ServerPlayer> targets, Action action, AdvancementHolder advancement, String criterionName) throws CommandSyntaxException {
        int i = 0;
        Advancement advancement1 = advancement.value();
        if (!advancement1.criteria().containsKey(criterionName)) {
            throw ERROR_CRITERION_NOT_FOUND.create(Advancement.name(advancement), criterionName);
        }
        for (ServerPlayer serverPlayer : targets) {
            if (!action.performCriterion(serverPlayer, advancement, criterionName)) continue;
            ++i;
        }
        if (i == 0) {
            if (targets.size() == 1) {
                throw ERROR_NO_ACTION_PERFORMED.create(Component.translatable(action.getKey() + ".criterion.to.one.failure", criterionName, Advancement.name(advancement), targets.iterator().next().getDisplayName()));
            }
            throw ERROR_NO_ACTION_PERFORMED.create(Component.translatable(action.getKey() + ".criterion.to.many.failure", criterionName, Advancement.name(advancement), targets.size()));
        }
        if (targets.size() == 1) {
            source.sendSuccess(() -> Component.translatable(action.getKey() + ".criterion.to.one.success", criterionName, Advancement.name(advancement), ((ServerPlayer)targets.iterator().next()).getDisplayName()), true);
        } else {
            source.sendSuccess(() -> Component.translatable(action.getKey() + ".criterion.to.many.success", criterionName, Advancement.name(advancement), targets.size()), true);
        }
        return i;
    }

    private static List<AdvancementHolder> getAdvancements(CommandContext<CommandSourceStack> context, AdvancementHolder advancement, Mode mode) {
        AdvancementTree advancementTree = context.getSource().getServer().getAdvancements().tree();
        AdvancementNode advancementNode = advancementTree.get(advancement);
        if (advancementNode == null) {
            return List.of(advancement);
        }
        ArrayList<AdvancementHolder> list = new ArrayList<AdvancementHolder>();
        if (mode.parents) {
            for (AdvancementNode advancementNode1 = advancementNode.parent(); advancementNode1 != null; advancementNode1 = advancementNode1.parent()) {
                list.add(advancementNode1.holder());
            }
        }
        list.add(advancement);
        if (mode.children) {
            AdvancementCommands.addChildren(advancementNode, list);
        }
        return list;
    }

    private static void addChildren(AdvancementNode node, List<AdvancementHolder> output) {
        for (AdvancementNode advancementNode : node.children()) {
            output.add(advancementNode.holder());
            AdvancementCommands.addChildren(advancementNode, output);
        }
    }

    static enum Action {
        GRANT("grant"){

            @Override
            protected boolean perform(ServerPlayer player, AdvancementHolder advancement) {
                AdvancementProgress orStartProgress = player.getAdvancements().getOrStartProgress(advancement);
                if (orStartProgress.isDone()) {
                    return false;
                }
                for (String string : orStartProgress.getRemainingCriteria()) {
                    player.getAdvancements().award(advancement, string);
                }
                return true;
            }

            @Override
            protected boolean performCriterion(ServerPlayer player, AdvancementHolder advancement, String criterionName) {
                return player.getAdvancements().award(advancement, criterionName);
            }
        }
        ,
        REVOKE("revoke"){

            @Override
            protected boolean perform(ServerPlayer player, AdvancementHolder advancement) {
                AdvancementProgress orStartProgress = player.getAdvancements().getOrStartProgress(advancement);
                if (!orStartProgress.hasProgress()) {
                    return false;
                }
                for (String string : orStartProgress.getCompletedCriteria()) {
                    player.getAdvancements().revoke(advancement, string);
                }
                return true;
            }

            @Override
            protected boolean performCriterion(ServerPlayer player, AdvancementHolder advancement, String criterionName) {
                return player.getAdvancements().revoke(advancement, criterionName);
            }
        };

        private final String key;

        private Action(String key) {
            this.key = "commands.advancement." + key;
        }

        public int perform(ServerPlayer player, Iterable<AdvancementHolder> advancements, boolean grantEverything) {
            int i = 0;
            if (!grantEverything) {
                player.getAdvancements().flushDirty(player, true);
            }
            for (AdvancementHolder advancementHolder : advancements) {
                if (!this.perform(player, advancementHolder)) continue;
                ++i;
            }
            if (!grantEverything) {
                player.getAdvancements().flushDirty(player, false);
            }
            return i;
        }

        protected abstract boolean perform(ServerPlayer var1, AdvancementHolder var2);

        protected abstract boolean performCriterion(ServerPlayer var1, AdvancementHolder var2, String var3);

        protected String getKey() {
            return this.key;
        }
    }

    static enum Mode {
        ONLY(false, false),
        THROUGH(true, true),
        FROM(false, true),
        UNTIL(true, false),
        EVERYTHING(true, true);

        final boolean parents;
        final boolean children;

        private Mode(boolean parents, boolean children) {
            this.parents = parents;
            this.children = children;
        }
    }
}

