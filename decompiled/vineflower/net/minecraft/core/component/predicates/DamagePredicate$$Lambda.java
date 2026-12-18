package net.minecraft.core.component.predicates;

import java.util.function.BiFunction;
import net.minecraft.advancements.criterion.MinMaxBounds;

// $VF: synthetic class
final class DamagePredicate$$Lambda implements BiFunction {
   private DamagePredicate$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new DamagePredicate((MinMaxBounds.Ints)var1, (MinMaxBounds.Ints)var2);
   }
}
