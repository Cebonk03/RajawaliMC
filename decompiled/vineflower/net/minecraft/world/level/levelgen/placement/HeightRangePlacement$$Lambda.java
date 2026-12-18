package net.minecraft.world.level.levelgen.placement;

import java.util.function.Function;
import net.minecraft.world.level.levelgen.heightproviders.HeightProvider;

// $VF: synthetic class
final class HeightRangePlacement$$Lambda implements Function {
   private HeightRangePlacement$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return new HeightRangePlacement((HeightProvider)var1);
   }
}
