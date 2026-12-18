package net.minecraft.world.item;

import java.util.List;
import java.util.function.Function;
import net.minecraft.advancements.criterion.BlockPredicate;

// $VF: synthetic class
final class AdventureModePredicate$$Lambda implements Function {
   private AdventureModePredicate$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return new AdventureModePredicate((List<BlockPredicate>)var1);
   }
}
