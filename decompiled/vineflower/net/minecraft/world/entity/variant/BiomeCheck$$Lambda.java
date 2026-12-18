package net.minecraft.world.entity.variant;

import java.util.function.Function;
import net.minecraft.core.HolderSet;
import net.minecraft.world.level.biome.Biome;

// $VF: synthetic class
final class BiomeCheck$$Lambda implements Function {
   private BiomeCheck$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return new BiomeCheck((HolderSet<Biome>)var1);
   }
}
