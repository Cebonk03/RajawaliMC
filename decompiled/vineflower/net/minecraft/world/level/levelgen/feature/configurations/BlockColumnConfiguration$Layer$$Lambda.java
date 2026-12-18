package net.minecraft.world.level.levelgen.feature.configurations;

import java.util.function.BiFunction;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;

// $VF: synthetic class
final class BlockColumnConfiguration$Layer$$Lambda implements BiFunction {
   private BlockColumnConfiguration$Layer$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new BlockColumnConfiguration.Layer((IntProvider)var1, (BlockStateProvider)var2);
   }
}
