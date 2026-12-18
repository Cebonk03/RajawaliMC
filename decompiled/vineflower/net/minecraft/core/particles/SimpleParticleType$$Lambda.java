package net.minecraft.core.particles;

import java.util.function.Supplier;

// $VF: synthetic class
final class SimpleParticleType$$Lambda implements Supplier {
   private final SimpleParticleType arg$1;

   private SimpleParticleType$$Lambda(SimpleParticleType var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object get() {
      return this.arg$1.getType();
   }
}
