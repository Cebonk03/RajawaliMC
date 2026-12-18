package net.minecraft.world.level.block;

import java.util.Map;
import java.util.function.Function;
import net.minecraft.world.level.block.state.BlockState;

// $VF: synthetic class
final class MossyCarpetBlock$$Lambda implements Function {
   private final Map arg$1;
   private final Map arg$2;

   private MossyCarpetBlock$$Lambda(Map var1, Map var2) {
      this.arg$1 = var1;
      this.arg$2 = var2;
   }

   @Override
   public Object apply(Object var1) {
      return MossyCarpetBlock.lambda$makeShapes$0(this.arg$1, this.arg$2, (BlockState)var1);
   }
}
