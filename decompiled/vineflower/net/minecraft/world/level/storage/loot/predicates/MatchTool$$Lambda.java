package net.minecraft.world.level.storage.loot.predicates;

import java.util.Optional;
import java.util.function.Function;
import net.minecraft.advancements.criterion.ItemPredicate;

// $VF: synthetic class
final class MatchTool$$Lambda implements Function {
   private MatchTool$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return new MatchTool((Optional<ItemPredicate>)var1);
   }
}
