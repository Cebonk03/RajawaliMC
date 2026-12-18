package com.mojang.brigadier.tree;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.RedirectModifier;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.context.CommandContextBuilder;
import com.mojang.brigadier.context.StringRange;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.Collection;
import java.util.Collections;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;
import java.util.function.Predicate;

public class LiteralCommandNode<S> extends CommandNode<S> {
   private final String literal;
   private final String literalLowerCase;
   private final String nonPrefixed;

   public LiteralCommandNode(String literal, Command<S> command, Predicate<S> requirement, CommandNode<S> redirect, RedirectModifier<S> modifier, boolean forks) {
      super(command, requirement, redirect, modifier, forks);
      this.literal = literal;
      this.literalLowerCase = literal.toLowerCase(Locale.ROOT);
      if (literal.startsWith("minecraft:")) {
         this.nonPrefixed = literal.substring("minecraft:".length());
      } else {
         this.nonPrefixed = null;
      }
   }

   public String getLiteral() {
      return this.literal;
   }

   @Override
   public String getName() {
      return this.literal;
   }

   @Override
   public void parse(StringReader reader, CommandContextBuilder<S> contextBuilder) throws CommandSyntaxException {
      int start = reader.getCursor();
      int end = this.parse(reader, false);
      if (end == -1 && this.nonPrefixed != null) {
         end = this.parse(reader, true);
      }

      if (end > -1) {
         contextBuilder.withNode(this, StringRange.between(start, end));
      } else {
         throw CommandSyntaxException.BUILT_IN_EXCEPTIONS.literalIncorrect().createWithContext(reader, this.literal);
      }
   }

   private int parse(StringReader reader, boolean secondPass) {
      String literal = secondPass ? this.nonPrefixed : this.literal;
      int start = reader.getCursor();
      if (reader.canRead(literal.length())) {
         int end = start + literal.length();
         if (reader.getString().substring(start, end).equals(literal)) {
            reader.setCursor(end);
            if (!reader.canRead() || reader.peek() == ' ') {
               return end;
            }

            reader.setCursor(start);
         }
      }

      return -1;
   }

   @Override
   public CompletableFuture<Suggestions> listSuggestions(CommandContext<S> context, SuggestionsBuilder builder) {
      return this.literalLowerCase.startsWith(builder.getRemainingLowerCase()) ? builder.suggest(this.literal).buildFuture() : Suggestions.empty();
   }

   @Override
   public boolean isValidInput(String input) {
      return this.parse(new StringReader(input), false) > -1;
   }

   @Override
   public boolean equals(Object o) {
      if (this == o) {
         return true;
      } else if (!(o instanceof LiteralCommandNode that)) {
         return false;
      } else {
         return !this.literal.equals(that.literal) ? false : super.equals(o);
      }
   }

   @Override
   public String getUsageText() {
      return this.literal;
   }

   @Override
   public int hashCode() {
      int result = this.literal.hashCode();
      return 31 * result + super.hashCode();
   }

   public LiteralArgumentBuilder<S> createBuilder() {
      LiteralArgumentBuilder<S> builder = LiteralArgumentBuilder.literal(this.literal);
      builder.requires(this.getRequirement());
      builder.forward(this.getRedirect(), this.getRedirectModifier(), this.isFork());
      if (this.getCommand() != null) {
         builder.executes(this.getCommand());
      }

      return builder;
   }

   @Override
   protected String getSortedKey() {
      return this.literal;
   }

   @Override
   public Collection<String> getExamples() {
      return Collections.singleton(this.literal);
   }

   @Override
   public String toString() {
      return "<literal " + this.literal + ">";
   }
}
