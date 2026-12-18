package net.minecraft.core;

import java.util.Map.Entry;
import java.util.function.Function;

// $VF: synthetic class
final class RegistryAccess$1$$Lambda implements Function {
   private RegistryAccess$1$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return RegistryAccess.RegistryEntry.fromMapEntry((Entry)var1);
   }
}
