package net.minecraft.world.level.levelgen;

import java.util.function.Predicate;
import net.minecraft.world.level.block.state.BlockState;

// $VF: synthetic class
final class Heightmap$$Lambda implements Predicate {
   private Heightmap$$Lambda() {
   }

   @Override
   public boolean test(Object var1) {
      return ((BlockState)var1).blocksMotion();
   }
}
