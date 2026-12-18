package io.papermc.paper.registry.data.util;

import java.util.function.Supplier;
import net.minecraft.resources.RegistryOps;

// $VF: synthetic class
final class Conversions$$Lambda implements Supplier {
   private final RegistryOps.RegistryInfoLookup arg$1;

   private Conversions$$Lambda(RegistryOps.RegistryInfoLookup var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object get() {
      return Conversions.lambda$new$0(this.arg$1);
   }
}
