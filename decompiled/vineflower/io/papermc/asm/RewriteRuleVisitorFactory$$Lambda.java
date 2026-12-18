package io.papermc.asm;

import java.util.function.Consumer;
import java.util.function.Supplier;

// $VF: synthetic class
final class RewriteRuleVisitorFactory$$Lambda implements Supplier {
   private final Consumer arg$1;

   private RewriteRuleVisitorFactory$$Lambda(Consumer var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object get() {
      return RewriteRuleVisitorFactory.lambda$create$1(this.arg$1);
   }
}
