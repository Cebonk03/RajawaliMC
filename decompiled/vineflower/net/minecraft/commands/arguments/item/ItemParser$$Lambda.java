package net.minecraft.commands.arguments.item;

import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.function.Function;

// $VF: synthetic class
final class ItemParser$$Lambda implements Function {
   private ItemParser$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return ((SuggestionsBuilder)var1).buildFuture();
   }
}
