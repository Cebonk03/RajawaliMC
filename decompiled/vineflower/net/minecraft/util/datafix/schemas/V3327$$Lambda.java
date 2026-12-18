package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.schemas.Schema;
import java.util.function.Supplier;

// $VF: synthetic class
final class V3327$$Lambda implements Supplier {
   private final Schema arg$1;

   private V3327$$Lambda(Schema var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object get() {
      return V3327.lambda$registerBlockEntities$1(this.arg$1);
   }
}
