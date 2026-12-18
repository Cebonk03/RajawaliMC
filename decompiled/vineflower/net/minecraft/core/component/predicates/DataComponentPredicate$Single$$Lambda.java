package net.minecraft.core.component.predicates;

import java.util.function.Function;

// $VF: synthetic class
final class DataComponentPredicate$Single$$Lambda implements Function {
   private final DataComponentPredicate.Type arg$1;

   private DataComponentPredicate$Single$$Lambda(DataComponentPredicate.Type var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object apply(Object var1) {
      return DataComponentPredicate.Single.lambda$wrapCodec$0(this.arg$1, (DataComponentPredicate)var1);
   }
}
