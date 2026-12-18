package net.minecraft.world.attribute;

import java.util.function.Consumer;

// $VF: synthetic class
final class EnvironmentAttributeSystem$$Lambda implements Consumer {
   private EnvironmentAttributeSystem$$Lambda() {
   }

   @Override
   public void accept(Object var1) {
      ((EnvironmentAttributeSystem.ValueSampler)var1).invalidateTickCache();
   }
}
