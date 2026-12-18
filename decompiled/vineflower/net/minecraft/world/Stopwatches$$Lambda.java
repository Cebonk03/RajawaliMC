package net.minecraft.world;

import java.util.function.BiConsumer;
import net.minecraft.resources.Identifier;

// $VF: synthetic class
final class Stopwatches$$Lambda implements BiConsumer {
   private final Stopwatches arg$1;
   private final long arg$2;

   private Stopwatches$$Lambda(Stopwatches var1, long var2) {
      this.arg$1 = var1;
      this.arg$2 = var2;
   }

   @Override
   public void accept(Object var1, Object var2) {
      Stopwatches.lambda$unpack$0(this.arg$1, this.arg$2, (Identifier)var1, (Long)var2);
   }
}
