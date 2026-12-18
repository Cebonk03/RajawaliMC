package net.minecraft.world.level.block.state;

import java.util.function.Function;
import net.minecraft.world.level.block.Block;

// $VF: synthetic class
final class BlockBehaviour$$Lambda implements Function {
   private BlockBehaviour$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return ((Block)var1).properties();
   }
}
