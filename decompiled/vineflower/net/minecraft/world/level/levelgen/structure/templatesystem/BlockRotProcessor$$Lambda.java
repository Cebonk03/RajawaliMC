package net.minecraft.world.level.levelgen.structure.templatesystem;

import java.util.Optional;
import java.util.function.BiFunction;
import net.minecraft.core.HolderSet;
import net.minecraft.world.level.block.Block;

// $VF: synthetic class
final class BlockRotProcessor$$Lambda implements BiFunction {
   private BlockRotProcessor$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new BlockRotProcessor((Optional<HolderSet<Block>>)var1, (Float)var2);
   }
}
