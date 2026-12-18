package ca.spottedleaf.dataconverter.minecraft.versions;

import java.util.Map;
import java.util.function.Function;

// $VF: synthetic class
final class V3800$$Lambda implements Function {
   private final Map arg$1;

   private V3800$$Lambda(Map var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object apply(Object var1) {
      return this.arg$1.get((String)var1);
   }
}
