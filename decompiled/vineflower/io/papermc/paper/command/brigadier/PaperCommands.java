package io.papermc.paper.command.brigadier;

import com.google.common.base.Preconditions;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.mojang.brigadier.tree.CommandNode;
import com.mojang.brigadier.tree.LiteralCommandNode;
import io.papermc.paper.command.brigadier.bukkit.BukkitCommandNode;
import io.papermc.paper.plugin.configuration.PluginMeta;
import io.papermc.paper.plugin.lifecycle.event.LifecycleEventOwner;
import io.papermc.paper.plugin.lifecycle.event.registrar.PaperRegistrar;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import net.minecraft.commands.CommandBuildContext;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.Unmodifiable;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
public class PaperCommands implements Commands, PaperRegistrar<LifecycleEventOwner> {
   public static final PaperCommands INSTANCE = new PaperCommands();
   private @Nullable LifecycleEventOwner currentContext;
   private @Nullable CommandDispatcher<CommandSourceStack> dispatcher;
   private @Nullable CommandBuildContext buildContext;
   private boolean invalid = false;

   @Override
   public void setCurrentContext(@Nullable LifecycleEventOwner context) {
      this.currentContext = context;
   }

   public void setDispatcher(final net.minecraft.commands.Commands commands, CommandBuildContext commandBuildContext) {
      this.invalid = false;
      this.dispatcher = new CommandDispatcher<>(new ApiMirrorRootNode() {
         @Override
         public CommandDispatcher<net.minecraft.commands.CommandSourceStack> getDispatcher() {
            return commands.getDispatcher();
         }
      });
      this.buildContext = commandBuildContext;
   }

   public void setValid() {
      this.invalid = false;
   }

   @Override
   public void invalidate() {
      this.invalid = true;
   }

   public CommandDispatcher<CommandSourceStack> getDispatcherInternal() {
      Preconditions.checkState(this.dispatcher != null, "the dispatcher hasn't been set yet");
      return this.dispatcher;
   }

   public CommandBuildContext getBuildContext() {
      Preconditions.checkState(this.buildContext != null, "the build context hasn't been set yet");
      return this.buildContext;
   }

   @Override
   public CommandDispatcher<CommandSourceStack> getDispatcher() {
      Preconditions.checkState(!this.invalid && this.dispatcher != null, "cannot access the dispatcher in this context");
      return this.dispatcher;
   }

   @Override
   public @Unmodifiable Set<String> register(LiteralCommandNode<CommandSourceStack> node, @Nullable String description, Collection<String> aliases) {
      return this.register(Objects.requireNonNull(this.currentContext, "No lifecycle owner context is set").getPluginMeta(), node, description, aliases);
   }

   @Override
   public @Unmodifiable Set<String> register(
      PluginMeta pluginMeta, LiteralCommandNode<CommandSourceStack> node, @Nullable String description, Collection<String> aliases
   ) {
      return this.registerWithFlags(pluginMeta, node, description, aliases, Set.of());
   }

   @Override
   public @Unmodifiable Set<String> registerWithFlags(
      PluginMeta pluginMeta,
      LiteralCommandNode<CommandSourceStack> node,
      @Nullable String description,
      Collection<String> aliases,
      Set<CommandRegistrationFlag> flags
   ) {
      return this.registerWithFlagsInternal(pluginMeta, pluginMeta.namespace(), null, node, description, aliases, flags);
   }

   public @Unmodifiable Set<String> registerWithFlagsInternal(
      @Nullable PluginMeta pluginMeta,
      String namespace,
      @Nullable String helpNamespaceOverride,
      LiteralCommandNode<CommandSourceStack> node,
      @Nullable String description,
      Collection<String> aliases,
      Set<CommandRegistrationFlag> flags
   ) {
      APICommandMeta meta = new APICommandMeta(pluginMeta, description, List.of(), helpNamespaceOverride);
      String literal = node.getLiteral();
      LiteralCommandNode<CommandSourceStack> pluginLiteral = PaperBrigadier.copyLiteral(namespace + ":" + literal, node);
      Set<String> registeredLabels = new HashSet<>(aliases.size() * 2 + 2);
      if (this.registerIntoDispatcher(pluginLiteral, true)) {
         registeredLabels.add(pluginLiteral.getLiteral());
      }

      if (this.registerIntoDispatcher(node, true)) {
         registeredLabels.add(literal);
      }

      List<String> registeredAliases = new ArrayList<>(aliases.size() * 2);

      for (String alias : aliases) {
         if (this.registerCopy(alias, pluginLiteral, meta)) {
            registeredAliases.add(alias);
         }

         if (this.registerCopy(namespace + ":" + alias, pluginLiteral, meta)) {
            registeredAliases.add(namespace + ":" + alias);
         }
      }

      pluginLiteral.apiCommandMeta = meta.withAliases(registeredAliases);
      node.apiCommandMeta = pluginLiteral.apiCommandMeta;
      registeredLabels.addAll(registeredAliases);
      return registeredLabels.isEmpty() ? Collections.emptySet() : Collections.unmodifiableSet(registeredLabels);
   }

   private boolean registerCopy(String aliasLiteral, LiteralCommandNode<CommandSourceStack> redirectTo, APICommandMeta meta) {
      LiteralCommandNode<CommandSourceStack> node = PaperBrigadier.copyLiteral(aliasLiteral, redirectTo);
      node.apiCommandMeta = meta;
      return this.registerIntoDispatcher(node, false);
   }

   private boolean registerIntoDispatcher(LiteralCommandNode<CommandSourceStack> node, boolean override) {
      CommandNode<CommandSourceStack> existingChild = this.getDispatcher().getRoot().getChild(node.getLiteral());
      if (existingChild != null && existingChild.apiCommandMeta == null && !(existingChild instanceof BukkitCommandNode)) {
         override = true;
      }

      if (existingChild != null && !override) {
         return false;
      }

      if (override) {
         this.getDispatcher().getRoot().removeCommand(node.getLiteral());
      }

      this.getDispatcher().getRoot().addChild(node);
      return true;
   }

   @Override
   public @Unmodifiable Set<String> register(String label, @Nullable String description, Collection<String> aliases, BasicCommand basicCommand) {
      return this.register(
         Objects.requireNonNull(this.currentContext, "No lifecycle owner context is set").getPluginMeta(), label, description, aliases, basicCommand
      );
   }

   @Override
   public @Unmodifiable Set<String> register(
      PluginMeta pluginMeta, String label, @Nullable String description, Collection<String> aliases, BasicCommand basicCommand
   ) {
      LiteralArgumentBuilder<CommandSourceStack> builder = Commands.literal(label)
         .requires(stack -> basicCommand.canUse(stack.getSender()))
         .then(Commands.argument("args", StringArgumentType.greedyString()).suggests((context, suggestionsBuilder) -> {
            String[] args = StringUtils.split(suggestionsBuilder.getRemaining());
            if (suggestionsBuilder.getRemaining().endsWith(" ")) {
               args = ArrayUtils.add(args, "");
            }

            SuggestionsBuilder offsetSuggestionsBuilder = suggestionsBuilder.createOffset(suggestionsBuilder.getInput().lastIndexOf(32) + 1);
            Collection<String> suggestions = basicCommand.suggest(context.getSource(), args);
            suggestions.forEach(offsetSuggestionsBuilder::suggest);
            return offsetSuggestionsBuilder.buildFuture();
         }).executes(stack -> {
            basicCommand.execute(stack.getSource(), StringUtils.split(stack.getArgument("args", String.class), ' '));
            return 1;
         }))
         .executes(stack -> {
            basicCommand.execute(stack.getSource(), new String[0]);
            return 1;
         });
      return this.register(pluginMeta, builder.build(), description, aliases);
   }
}
