package net.minecraft.server.packs;

import java.util.function.Function;

// $VF: synthetic class
final class VanillaPackResourcesBuilder$$Lambda implements Function {
   private final VanillaPackResourcesBuilder arg$1;

   private VanillaPackResourcesBuilder$$Lambda(VanillaPackResourcesBuilder var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object apply(Object var1) {
      return this.arg$1.lambda$build$4((PackType)var1);
   }
}
