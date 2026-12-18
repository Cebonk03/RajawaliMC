package net.minecraft.world.level.levelgen;

import java.util.function.Function;
import net.minecraft.resources.ResourceKey;

// $VF: synthetic class
final class RandomState$$Lambda implements Function {
   private final RandomState arg$1;
   private final ResourceKey arg$2;

   private RandomState$$Lambda(RandomState var1, ResourceKey var2) {
      this.arg$1 = var1;
      this.arg$2 = var2;
   }

   @Override
   public Object apply(Object var1) {
      return this.arg$1.lambda$getOrCreateNoise$0(this.arg$2, (ResourceKey)var1);
   }
}
