package net.minecraft.world.level.levelgen;

import java.util.function.Function;
import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.flat.FlatLevelGeneratorSettings;

// $VF: synthetic class
final class FlatLevelSource$$Lambda implements Function {
   private final FlatLevelGeneratorSettings arg$1;

   private FlatLevelSource$$Lambda(FlatLevelGeneratorSettings var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object apply(Object var1) {
      return this.arg$1.adjustGenerationSettings((Holder<Biome>)var1);
   }
}
