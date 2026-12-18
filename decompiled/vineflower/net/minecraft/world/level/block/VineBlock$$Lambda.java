package net.minecraft.world.level.block;

import java.util.Map;
import java.util.function.Function;
import net.minecraft.world.level.block.state.BlockState;

// $VF: synthetic class
final class VineBlock$$Lambda implements Function {
   private final Map arg$1;

   private VineBlock$$Lambda(Map var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object apply(Object var1) {
      return VineBlock.lambda$makeShapes$1(this.arg$1, (BlockState)var1);
   }
}
