package net.minecraft.world.item.enchantment.effects;

import java.util.function.BiFunction;
import net.minecraft.util.valueproviders.FloatProvider;

// $VF: synthetic class
final class SpawnParticlesEffect$VelocitySource$$Lambda implements BiFunction {
   private SpawnParticlesEffect$VelocitySource$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new SpawnParticlesEffect.VelocitySource((Float)var1, (FloatProvider)var2);
   }
}
