package net.minecraft.world.level.levelgen.placement;

import java.util.function.Function;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;

// $VF: synthetic class
final class BlockPredicateFilter$$Lambda implements Function {
   private BlockPredicateFilter$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return new BlockPredicateFilter((BlockPredicate)var1);
   }
}
