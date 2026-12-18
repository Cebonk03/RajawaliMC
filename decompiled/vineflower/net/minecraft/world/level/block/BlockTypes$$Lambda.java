package net.minecraft.world.level.block;

import java.util.function.Function;

// $VF: synthetic class
final class BlockTypes$$Lambda implements Function {
   private BlockTypes$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return ((Block)var1).codec();
   }
}
