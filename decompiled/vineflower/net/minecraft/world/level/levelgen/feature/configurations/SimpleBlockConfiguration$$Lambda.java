package net.minecraft.world.level.levelgen.feature.configurations;

import java.util.function.BiFunction;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;

// $VF: synthetic class
final class SimpleBlockConfiguration$$Lambda implements BiFunction {
   private SimpleBlockConfiguration$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new SimpleBlockConfiguration((BlockStateProvider)var1, (Boolean)var2);
   }
}
