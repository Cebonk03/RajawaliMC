package net.minecraft.core;

import java.util.Map;
import java.util.function.Consumer;

// $VF: synthetic class
final class LayeredRegistryAccess$$Lambda implements Consumer {
   private final Map arg$1;

   private LayeredRegistryAccess$$Lambda(Map var1) {
      this.arg$1 = var1;
   }

   @Override
   public void accept(Object var1) {
      LayeredRegistryAccess.lambda$collectRegistries$1(this.arg$1, (RegistryAccess.RegistryEntry)var1);
   }
}
