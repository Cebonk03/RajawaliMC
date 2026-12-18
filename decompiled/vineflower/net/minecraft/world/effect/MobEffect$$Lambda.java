package net.minecraft.world.effect;

import java.util.function.Function;
import net.minecraft.core.particles.ParticleOptions;

// $VF: synthetic class
final class MobEffect$$Lambda implements Function {
   private final ParticleOptions arg$1;

   private MobEffect$$Lambda(ParticleOptions var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object apply(Object var1) {
      return MobEffect.lambda$new$1(this.arg$1, (MobEffectInstance)var1);
   }
}
