package net.minecraft.world.level.biome;

import java.util.function.Function;
import net.minecraft.core.HolderGetter;
import net.minecraft.resources.ResourceKey;

// $VF: synthetic class
final class MultiNoiseBiomeSourceParameterList$$Lambda implements Function {
   private final HolderGetter arg$1;

   private MultiNoiseBiomeSourceParameterList$$Lambda(HolderGetter var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object apply(Object var1) {
      return this.arg$1.getOrThrow((ResourceKey)var1);
   }
}
