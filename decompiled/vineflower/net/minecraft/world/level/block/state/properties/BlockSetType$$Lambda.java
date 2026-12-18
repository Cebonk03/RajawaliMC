package net.minecraft.world.level.block.state.properties;

import java.util.Map;
import java.util.function.Function;

// $VF: synthetic class
final class BlockSetType$$Lambda implements Function {
   private final Map arg$1;

   private BlockSetType$$Lambda(Map var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object apply(Object var1) {
      return this.arg$1.get((String)var1);
   }
}
