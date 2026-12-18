package net.minecraft.commands.arguments;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.concurrent.CompletableFuture;

// $VF: synthetic class
final class ScoreHolderArgument$$Lambda implements SuggestionProvider {
   private ScoreHolderArgument$$Lambda() {
   }

   @Override
   public CompletableFuture getSuggestions(CommandContext var1, SuggestionsBuilder var2) {
      return ScoreHolderArgument.lambda$static$1(var1, var2);
   }
}
