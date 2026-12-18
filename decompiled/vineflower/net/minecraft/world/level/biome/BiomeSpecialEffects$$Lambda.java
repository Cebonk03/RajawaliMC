package net.minecraft.world.level.biome;

import com.mojang.datafixers.util.Function5;
import java.util.Optional;

// $VF: synthetic class
final class BiomeSpecialEffects$$Lambda implements Function5 {
   private BiomeSpecialEffects$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4, Object var5) {
      return new BiomeSpecialEffects(
         (Integer)var1, (Optional<Integer>)var2, (Optional<Integer>)var3, (Optional<Integer>)var4, (BiomeSpecialEffects.GrassColorModifier)var5
      );
   }
}
