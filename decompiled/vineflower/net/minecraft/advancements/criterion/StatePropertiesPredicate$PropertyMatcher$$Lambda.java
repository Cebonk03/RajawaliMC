package net.minecraft.advancements.criterion;

import java.util.function.BiFunction;

// $VF: synthetic class
final class StatePropertiesPredicate$PropertyMatcher$$Lambda implements BiFunction {
   private StatePropertiesPredicate$PropertyMatcher$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new StatePropertiesPredicate.PropertyMatcher((String)var1, (StatePropertiesPredicate.ValueMatcher)var2);
   }
}
