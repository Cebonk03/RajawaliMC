package net.minecraft.util.debug;

import java.util.Optional;
import java.util.function.BiFunction;
import net.minecraft.core.BlockPos;

// $VF: synthetic class
final class DebugBreezeInfo$$Lambda implements BiFunction {
   private DebugBreezeInfo$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new DebugBreezeInfo((Optional<Integer>)var1, (Optional<BlockPos>)var2);
   }
}
