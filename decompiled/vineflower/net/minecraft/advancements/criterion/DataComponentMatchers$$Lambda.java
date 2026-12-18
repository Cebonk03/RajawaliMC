package net.minecraft.advancements.criterion;

import java.util.Map;
import java.util.function.BiFunction;
import net.minecraft.core.component.DataComponentExactPredicate;
import net.minecraft.core.component.predicates.DataComponentPredicate;

// $VF: synthetic class
final class DataComponentMatchers$$Lambda implements BiFunction {
   private DataComponentMatchers$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new DataComponentMatchers((DataComponentExactPredicate)var1, (Map<DataComponentPredicate.Type<?>, DataComponentPredicate>)var2);
   }
}
