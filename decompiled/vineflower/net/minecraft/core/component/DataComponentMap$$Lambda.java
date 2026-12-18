package net.minecraft.core.component;

import java.util.function.Function;

// $VF: synthetic class
final class DataComponentMap$$Lambda implements Function {
   private DataComponentMap$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return ((DataComponentType)var1).codecOrThrow();
   }
}
