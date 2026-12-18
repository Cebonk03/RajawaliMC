package net.minecraft.world.level.levelgen.blockpredicates;

import java.util.function.Function;
import net.minecraft.world.level.block.Block;

// $VF: synthetic class
final class BlockPredicate$$Lambda implements Function {
   private BlockPredicate$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return ((Block)var1).builtInRegistryHolder();
   }
}
