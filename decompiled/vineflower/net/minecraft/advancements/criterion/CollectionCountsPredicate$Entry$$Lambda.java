package net.minecraft.advancements.criterion;

import java.util.function.BiFunction;
import java.util.function.Predicate;

// $VF: synthetic class
final class CollectionCountsPredicate$Entry$$Lambda implements BiFunction {
   private CollectionCountsPredicate$Entry$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new CollectionCountsPredicate.Entry((Predicate)var1, (MinMaxBounds.Ints)var2);
   }
}
