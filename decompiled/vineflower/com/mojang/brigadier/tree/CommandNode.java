package com.mojang.brigadier.tree;

import com.mojang.brigadier.AmbiguityConsumer;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.RedirectModifier;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.context.CommandContextBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import io.papermc.paper.command.brigadier.APICommandMeta;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.function.Predicate;
import net.minecraft.commands.CommandSource;
import net.minecraft.world.level.BaseCommandBlock;
import org.jetbrains.annotations.ApiStatus.Internal;

public abstract class CommandNode<S> implements Comparable<CommandNode<S>> {
   private final Map<String, CommandNode<S>> children = new LinkedHashMap<>();
   private final Map<String, LiteralCommandNode<S>> literals = new LinkedHashMap<>();
   private final Map<String, ArgumentCommandNode<S, ?>> arguments = new LinkedHashMap<>();
   public Predicate<S> requirement;
   private final CommandNode<S> redirect;
   private final RedirectModifier<S> modifier;
   private final boolean forks;
   private Command<S> command;
   public CommandNode<S> clientNode;
   public CommandNode<CommandSourceStack> unwrappedCached = null;
   public CommandNode<CommandSourceStack> wrappedCached = null;
   public APICommandMeta apiCommandMeta;

   public void removeCommand(String name) {
      this.children.remove(name);
      this.literals.remove(name);
      this.arguments.remove(name);
   }

   protected CommandNode(Command<S> command, Predicate<S> requirement, CommandNode<S> redirect, RedirectModifier<S> modifier, boolean forks) {
      this.command = command;
      this.requirement = requirement;
      this.redirect = redirect;
      this.modifier = modifier;
      this.forks = forks;
   }

   public Command<S> getCommand() {
      return this.command;
   }

   public Collection<CommandNode<S>> getChildren() {
      return this.children.values();
   }

   public CommandNode<S> getChild(String name) {
      return this.children.get(name);
   }

   public CommandNode<S> getRedirect() {
      return this.redirect;
   }

   public RedirectModifier<S> getRedirectModifier() {
      return this.modifier;
   }

   public boolean canUse(S source) {
      return this.requirement.test(source);
   }

   public void addChild(CommandNode<S> node) {
      if (node instanceof RootCommandNode) {
         throw new UnsupportedOperationException("Cannot add a RootCommandNode as a child to any other CommandNode");
      }

      CommandNode<S> child = this.children.get(node.getName());
      if (child != null) {
         if (node.getCommand() != null) {
            child.command = node.getCommand();
         }

         for (CommandNode<S> grandchild : node.getChildren()) {
            child.addChild(grandchild);
         }
      } else {
         this.children.put(node.getName(), node);
         if (node instanceof LiteralCommandNode) {
            this.literals.put(node.getName(), (LiteralCommandNode<S>)node);
         } else if (node instanceof ArgumentCommandNode) {
            this.arguments.put(node.getName(), (ArgumentCommandNode<S, ?>)node);
         }
      }
   }

   public void findAmbiguities(AmbiguityConsumer<S> consumer) {
      Set<String> matches = new HashSet<>();

      for (CommandNode<S> child : this.children.values()) {
         for (CommandNode<S> sibling : this.children.values()) {
            if (child != sibling) {
               for (String input : child.getExamples()) {
                  if (sibling.isValidInput(input)) {
                     matches.add(input);
                  }
               }

               if (matches.size() > 0) {
                  consumer.ambiguous(this, child, sibling, matches);
                  matches = new HashSet<>();
               }
            }
         }

         child.findAmbiguities(consumer);
      }
   }

   protected abstract boolean isValidInput(String var1);

   @Override
   public boolean equals(Object o) {
      if (this == o) {
         return true;
      } else if (!(o instanceof CommandNode<S> that)) {
         return false;
      } else if (!this.children.equals(that.children)) {
         return false;
      } else {
         return this.command != null ? this.command.equals(that.command) : that.command == null;
      }
   }

   @Override
   public int hashCode() {
      return 31 * this.children.hashCode() + (this.command != null ? this.command.hashCode() : 0);
   }

   public Predicate<S> getRequirement() {
      return this.requirement;
   }

   public abstract String getName();

   public abstract String getUsageText();

   public abstract void parse(StringReader var1, CommandContextBuilder<S> var2) throws CommandSyntaxException;

   public abstract CompletableFuture<Suggestions> listSuggestions(CommandContext<S> var1, SuggestionsBuilder var2) throws CommandSyntaxException;

   public abstract ArgumentBuilder<S, ?> createBuilder();

   protected abstract String getSortedKey();

   public Collection<? extends CommandNode<S>> getRelevantNodes(StringReader input) {
      return this.getRelevantNodes(input, null);
   }

   @Internal
   public Collection<? extends CommandNode<S>> getRelevantNodes(StringReader input, Object source) {
      if (this.literals.size() <= 0) {
         return this.arguments.values();
      }

      int cursor = input.getCursor();

      while (input.canRead() && input.peek() != ' ') {
         input.skip();
      }

      String text = input.getString().substring(cursor, input.getCursor());
      input.setCursor(cursor);
      LiteralCommandNode<S> literal = null;
      if (source instanceof net.minecraft.commands.CommandSourceStack css && css.source == CommandSource.NULL) {
         if (!text.contains(":")) {
            literal = this.literals.get("minecraft:" + text);
         }
      } else if (source instanceof net.minecraft.commands.CommandSourceStack css
         && css.source instanceof BaseCommandBlock.CloseableCommandBlockSource
         && css.getServer().server.getCommandBlockOverride(text)
         && !text.contains(":")) {
         literal = this.literals.get("minecraft:" + text);
      }

      if (literal == null) {
         literal = this.literals.get(text);
      }

      return literal != null ? Collections.singleton(literal) : this.arguments.values();
   }

   public int compareTo(CommandNode<S> o) {
      if (this instanceof LiteralCommandNode == (o instanceof LiteralCommandNode)) {
         return this.getSortedKey().compareTo(o.getSortedKey());
      } else {
         return o instanceof LiteralCommandNode ? 1 : -1;
      }
   }

   public boolean isFork() {
      return this.forks;
   }

   public abstract Collection<String> getExamples();

   public void clearAll() {
      this.children.clear();
      this.literals.clear();
      this.arguments.clear();
   }
}
