package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.schemas.Schema;
import java.util.function.Supplier;

// $VF: synthetic class
final class V3938$$Lambda implements Supplier {
   private final Schema arg$1;

   private V3938$$Lambda(Schema var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object get() {
      return V3938.lambda$registerEntities$1(this.arg$1);
   }
}
