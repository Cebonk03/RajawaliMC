package net.minecraft.world.level.levelgen.blockpredicates;

import java.util.function.BiFunction;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.block.Block;

// $VF: synthetic class
final class MatchingBlocksPredicate$$Lambda implements BiFunction {
   private MatchingBlocksPredicate$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new MatchingBlocksPredicate((Vec3i)var1, (HolderSet<Block>)var2);
   }
}
