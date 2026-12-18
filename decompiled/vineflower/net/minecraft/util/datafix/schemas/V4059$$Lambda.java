package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.schemas.Schema;
import java.util.function.Supplier;

// $VF: synthetic class
final class V4059$$Lambda implements Supplier {
   private final Schema arg$1;

   private V4059$$Lambda(Schema var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object get() {
      return V4059.lambda$components$1(this.arg$1);
   }
}
