package net.minecraft.world.level.block.state;

import java.util.function.Function;
import net.minecraft.world.level.block.Block;

// $VF: synthetic class
final class BlockState$$Lambda implements Function {
   private BlockState$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return ((Block)var1).defaultBlockState();
   }
}
