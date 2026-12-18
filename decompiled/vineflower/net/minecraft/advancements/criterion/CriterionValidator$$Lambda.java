package net.minecraft.advancements.criterion;

import java.util.function.Consumer;

// $VF: synthetic class
final class CriterionValidator$$Lambda implements Consumer {
   private final CriterionValidator arg$1;
   private final String arg$2;

   private CriterionValidator$$Lambda(CriterionValidator var1, String var2) {
      this.arg$1 = var1;
      this.arg$2 = var2;
   }

   @Override
   public void accept(Object var1) {
      this.arg$1.lambda$validateEntity$0(this.arg$2, (ContextAwarePredicate)var1);
   }
}
