package net.minecraft.world.level.levelgen.feature.rootplacers;

import java.util.function.BiFunction;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;

// $VF: synthetic class
final class AboveRootPlacement$$Lambda implements BiFunction {
   private AboveRootPlacement$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new AboveRootPlacement((BlockStateProvider)var1, (Float)var2);
   }
}
