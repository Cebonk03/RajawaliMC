package net.minecraft.world.level.levelgen.feature.stateproviders;

import java.util.function.BiFunction;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;

// $VF: synthetic class
final class RuleBasedBlockStateProvider$Rule$$Lambda implements BiFunction {
   private RuleBasedBlockStateProvider$Rule$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new RuleBasedBlockStateProvider.Rule((BlockPredicate)var1, (BlockStateProvider)var2);
   }
}
