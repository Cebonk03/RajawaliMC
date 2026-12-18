package net.minecraft.world.level.levelgen.placement;

import java.util.List;
import java.util.function.Function;
import net.minecraft.core.BlockPos;

// $VF: synthetic class
final class FixedPlacement$$Lambda implements Function {
   private FixedPlacement$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return new FixedPlacement((List<BlockPos>)var1);
   }
}
