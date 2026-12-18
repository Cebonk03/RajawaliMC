package net.minecraft.core;

import java.util.function.Supplier;
import net.minecraft.resources.ResourceKey;

// $VF: synthetic class
final class RegistryAccess$$Lambda implements Supplier {
   private final ResourceKey arg$1;

   private RegistryAccess$$Lambda(ResourceKey var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object get() {
      return RegistryAccess.lambda$lookupOrThrow$0(this.arg$1);
   }
}
