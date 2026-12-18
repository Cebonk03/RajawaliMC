package net.minecraft.world.attribute;

import java.util.function.BiFunction;
import net.minecraft.core.particles.ParticleOptions;

// $VF: synthetic class
final class AmbientParticle$$Lambda implements BiFunction {
   private AmbientParticle$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new AmbientParticle((ParticleOptions)var1, (Float)var2);
   }
}
