package net.minecraft.core.registries;

import java.util.function.Consumer;
import net.minecraft.core.Registry;

// $VF: synthetic class
final class BuiltInRegistries$$Lambda implements Consumer {
   private final Registry arg$1;

   private BuiltInRegistries$$Lambda(Registry var1) {
      this.arg$1 = var1;
   }

   @Override
   public void accept(Object var1) {
      BuiltInRegistries.lambda$validate$51(this.arg$1, (Registry)var1);
   }
}
