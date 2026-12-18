package ca.spottedleaf.dataconverter.minecraft.versions;

import java.util.HashMap;
import java.util.function.Function;

// $VF: synthetic class
final class V2846$$Lambda implements Function {
   private final HashMap arg$1;

   private V2846$$Lambda(HashMap var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object apply(Object var1) {
      return this.arg$1.get((String)var1);
   }
}
