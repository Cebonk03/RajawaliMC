package net.minecraft.server.dedicated;

import java.util.function.Function;
import java.util.function.UnaryOperator;

// $VF: synthetic class
final class Settings$$Lambda implements Function {
   private final Function arg$1;
   private final UnaryOperator arg$2;

   private Settings$$Lambda(Function var1, UnaryOperator var2) {
      this.arg$1 = var1;
      this.arg$2 = var2;
   }

   @Override
   public Object apply(Object var1) {
      return Settings.lambda$get$2(this.arg$1, this.arg$2, (String)var1);
   }
}
