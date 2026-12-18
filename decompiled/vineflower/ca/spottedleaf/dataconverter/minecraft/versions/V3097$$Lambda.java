package ca.spottedleaf.dataconverter.minecraft.versions;

import java.util.Set;
import java.util.function.Predicate;

// $VF: synthetic class
final class V3097$$Lambda implements Predicate {
   private final Set arg$1;

   private V3097$$Lambda(Set var1) {
      this.arg$1 = var1;
   }

   @Override
   public boolean test(Object var1) {
      return this.arg$1.contains((String)var1);
   }
}
