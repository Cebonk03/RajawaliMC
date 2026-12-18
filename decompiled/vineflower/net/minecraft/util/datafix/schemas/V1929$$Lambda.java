package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.schemas.Schema;
import java.util.function.Function;

// $VF: synthetic class
final class V1929$$Lambda implements Function {
   private final Schema arg$1;

   private V1929$$Lambda(Schema var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object apply(Object var1) {
      return V1929.lambda$registerEntities$1(this.arg$1, (String)var1);
   }
}
