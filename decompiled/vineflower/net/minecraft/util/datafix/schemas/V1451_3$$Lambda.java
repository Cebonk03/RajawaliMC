package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.schemas.Schema;
import java.util.function.Supplier;

// $VF: synthetic class
final class V1451_3$$Lambda implements Supplier {
   private final Schema arg$1;

   private V1451_3$$Lambda(Schema var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object get() {
      return V1451_3.lambda$registerEntities$11(this.arg$1);
   }
}
