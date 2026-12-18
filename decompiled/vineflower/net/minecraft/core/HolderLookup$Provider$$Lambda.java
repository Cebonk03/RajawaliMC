package net.minecraft.core;

import java.util.function.Supplier;
import net.minecraft.resources.ResourceKey;

// $VF: synthetic class
final class HolderLookup$Provider$$Lambda implements Supplier {
   private final ResourceKey arg$1;

   private HolderLookup$Provider$$Lambda(ResourceKey var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object get() {
      return HolderLookup.Provider.lambda$lookupOrThrow$0(this.arg$1);
   }
}
