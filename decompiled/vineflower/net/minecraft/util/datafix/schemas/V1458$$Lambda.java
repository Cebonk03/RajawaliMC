package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.schemas.Schema;
import java.util.Map;
import java.util.function.Supplier;

// $VF: synthetic class
final class V1458$$Lambda implements Supplier {
   private final Schema arg$1;
   private final Map arg$2;

   private V1458$$Lambda(Schema var1, Map var2) {
      this.arg$1 = var1;
      this.arg$2 = var2;
   }

   @Override
   public Object get() {
      return V1458.lambda$registerTypes$0(this.arg$1, this.arg$2);
   }
}
