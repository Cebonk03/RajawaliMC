package net.minecraft.core;

import java.util.function.Supplier;
import net.minecraft.resources.ResourceKey;

// $VF: synthetic class
final class HolderGetter$$Lambda implements Supplier {
   private final ResourceKey arg$1;

   private HolderGetter$$Lambda(ResourceKey var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object get() {
      return HolderGetter.lambda$getOrThrow$0(this.arg$1);
   }
}
