package net.minecraft.core.component;

import java.util.Map.Entry;
import java.util.function.Function;

// $VF: synthetic class
final class DataComponentExactPredicate$$Lambda implements Function {
   private DataComponentExactPredicate$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return TypedDataComponent.fromEntryUnchecked((Entry<DataComponentType<?>, Object>)var1);
   }
}
