package net.minecraft.world.level.block;

import java.util.Map;
import java.util.function.Function;
import net.minecraft.world.level.block.state.BlockState;

// $VF: synthetic class
final class BigDripleafBlock$$Lambda implements Function {
   private final Map arg$1;

   private BigDripleafBlock$$Lambda(Map var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object apply(Object var1) {
      return BigDripleafBlock.lambda$makeShapes$1(this.arg$1, (BlockState)var1);
   }
}
