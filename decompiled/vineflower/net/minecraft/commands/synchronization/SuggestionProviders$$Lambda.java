package net.minecraft.commands.synchronization;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.concurrent.CompletableFuture;

// $VF: synthetic class
final class SuggestionProviders$$Lambda implements SuggestionProvider {
   private SuggestionProviders$$Lambda() {
   }

   @Override
   public CompletableFuture getSuggestions(CommandContext var1, SuggestionsBuilder var2) {
      return SuggestionProviders.lambda$static$3(var1, var2);
   }
}
