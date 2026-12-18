package net.minecraft.core;

import java.util.function.Function;
import net.minecraft.resources.ResourceKey;

// $VF: synthetic class
final class MappedRegistry$$Lambda implements Function {
   private final MappedRegistry arg$1;

   private MappedRegistry$$Lambda(MappedRegistry var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object apply(Object var1) {
      return this.arg$1.lambda$getOrCreateHolderOrThrow$2((ResourceKey)var1);
   }
}
