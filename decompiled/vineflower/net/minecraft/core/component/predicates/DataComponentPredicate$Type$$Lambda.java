package net.minecraft.core.component.predicates;

import java.util.function.Function;
import net.minecraft.core.component.DataComponentType;

// $VF: synthetic class
final class DataComponentPredicate$Type$$Lambda implements Function {
   private DataComponentPredicate$Type$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return DataComponentPredicate.AnyValueType.create((DataComponentType<?>)var1);
   }
}
