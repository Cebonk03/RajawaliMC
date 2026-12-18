package net.minecraft.world.level.levelgen.placement;

import java.util.function.BiFunction;
import net.minecraft.util.valueproviders.IntProvider;

// $VF: synthetic class
final class RandomOffsetPlacement$$Lambda implements BiFunction {
   private RandomOffsetPlacement$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new RandomOffsetPlacement((IntProvider)var1, (IntProvider)var2);
   }
}
