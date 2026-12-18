package net.minecraft.world.level.levelgen.feature.stateproviders;

import java.util.List;
import java.util.function.BiFunction;

// $VF: synthetic class
final class RuleBasedBlockStateProvider$$Lambda implements BiFunction {
   private RuleBasedBlockStateProvider$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new RuleBasedBlockStateProvider((BlockStateProvider)var1, (List<RuleBasedBlockStateProvider.Rule>)var2);
   }
}
