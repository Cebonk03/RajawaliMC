package ca.spottedleaf.dataconverter.minecraft.versions;

import java.util.HashMap;
import java.util.function.Function;

// $VF: synthetic class
final class V1475$$Lambda implements Function {
   private final HashMap arg$1;

   private V1475$$Lambda(HashMap var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object apply(Object var1) {
      return this.arg$1.get((String)var1);
   }
}
