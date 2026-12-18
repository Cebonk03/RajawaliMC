package net.minecraft.world.level.block.state.pattern;

import java.util.function.Predicate;

// $VF: synthetic class
final class BlockInWorld$$Lambda implements Predicate {
   private final Predicate arg$1;

   private BlockInWorld$$Lambda(Predicate var1) {
      this.arg$1 = var1;
   }

   @Override
   public boolean test(Object var1) {
      return BlockInWorld.lambda$hasState$0(this.arg$1, (BlockInWorld)var1);
   }
}
