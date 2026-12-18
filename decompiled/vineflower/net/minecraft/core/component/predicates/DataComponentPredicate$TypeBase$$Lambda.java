package net.minecraft.core.component.predicates;

import java.util.function.Function;

// $VF: synthetic class
final class DataComponentPredicate$TypeBase$$Lambda implements Function {
   private DataComponentPredicate$TypeBase$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return ((DataComponentPredicate.Single)var1).predicate();
   }
}
