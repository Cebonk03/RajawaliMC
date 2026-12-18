package io.papermc.paper.registry;

import java.util.function.Supplier;
import net.minecraft.resources.ResourceKey;

// $VF: synthetic class
final class PaperRegistries$$Lambda implements Supplier {
   private final ResourceKey arg$1;

   private PaperRegistries$$Lambda(ResourceKey var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object get() {
      return PaperRegistries.lambda$registryFromNms$1(this.arg$1);
   }
}
