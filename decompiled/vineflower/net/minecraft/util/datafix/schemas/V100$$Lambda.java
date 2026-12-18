package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.schemas.Schema;
import java.util.function.Supplier;

// $VF: synthetic class
final class V100$$Lambda implements Supplier {
   private final Schema arg$1;

   private V100$$Lambda(Schema var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object get() {
      return V100.lambda$registerTypes$0(this.arg$1);
   }
}
