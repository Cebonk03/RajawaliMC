package net.minecraft.core.particles;

import java.util.function.Function;

// $VF: synthetic class
final class ParticleTypes$$Lambda implements Function {
   private ParticleTypes$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return ((ParticleType)var1).streamCodec();
   }
}
