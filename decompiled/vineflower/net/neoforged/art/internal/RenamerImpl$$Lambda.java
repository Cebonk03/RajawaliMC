package net.neoforged.art.internal;

import java.util.Comparator;
import net.neoforged.art.api.Transformer;

// $VF: synthetic class
final class RenamerImpl$$Lambda implements Comparator {
   private final RenamerImpl arg$1;

   private RenamerImpl$$Lambda(RenamerImpl var1) {
      this.arg$1 = var1;
   }

   @Override
   public int compare(Object var1, Object var2) {
      return this.arg$1.compare((Transformer.Entry)var1, (Transformer.Entry)var2);
   }
}
