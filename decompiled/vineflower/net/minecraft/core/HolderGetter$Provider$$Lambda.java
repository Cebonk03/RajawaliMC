package net.minecraft.core;

import java.util.function.Function;
import net.minecraft.resources.ResourceKey;

// $VF: synthetic class
final class HolderGetter$Provider$$Lambda implements Function {
   private final ResourceKey arg$1;

   private HolderGetter$Provider$$Lambda(ResourceKey var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object apply(Object var1) {
      return HolderGetter.Provider.lambda$get$1(this.arg$1, (HolderGetter)var1);
   }
}
