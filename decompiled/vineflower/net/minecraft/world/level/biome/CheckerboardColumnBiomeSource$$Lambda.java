package net.minecraft.world.level.biome;

import java.util.function.BiFunction;
import net.minecraft.core.HolderSet;

// $VF: synthetic class
final class CheckerboardColumnBiomeSource$$Lambda implements BiFunction {
   private CheckerboardColumnBiomeSource$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new CheckerboardColumnBiomeSource((HolderSet<Biome>)var1, (Integer)var2);
   }
}
