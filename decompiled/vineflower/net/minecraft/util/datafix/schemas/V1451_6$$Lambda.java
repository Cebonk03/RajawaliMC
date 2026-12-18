package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.schemas.Schema;
import java.util.Map;
import java.util.function.Supplier;

// $VF: synthetic class
final class V1451_6$$Lambda implements Supplier {
   private final Map arg$1;
   private final Schema arg$2;

   private V1451_6$$Lambda(Map var1, Schema var2) {
      this.arg$1 = var1;
      this.arg$2 = var2;
   }

   @Override
   public Object get() {
      return V1451_6.lambda$registerTypes$2(this.arg$1, this.arg$2);
   }
}
