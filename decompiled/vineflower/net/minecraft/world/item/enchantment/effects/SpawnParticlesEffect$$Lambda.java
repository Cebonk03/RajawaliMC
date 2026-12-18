package net.minecraft.world.item.enchantment.effects;

import com.mojang.datafixers.util.Function6;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.util.valueproviders.FloatProvider;

// $VF: synthetic class
final class SpawnParticlesEffect$$Lambda implements Function6 {
   private SpawnParticlesEffect$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4, Object var5, Object var6) {
      return new SpawnParticlesEffect(
         (ParticleOptions)var1,
         (SpawnParticlesEffect.PositionSource)var2,
         (SpawnParticlesEffect.PositionSource)var3,
         (SpawnParticlesEffect.VelocitySource)var4,
         (SpawnParticlesEffect.VelocitySource)var5,
         (FloatProvider)var6
      );
   }
}
