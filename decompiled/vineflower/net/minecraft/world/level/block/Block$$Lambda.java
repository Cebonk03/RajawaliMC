package net.minecraft.world.level.block;

import com.google.common.collect.ImmutableMap;
import java.util.function.Function;
import net.minecraft.world.level.block.state.BlockState;

// $VF: synthetic class
final class Block$$Lambda implements Function {
   private final ImmutableMap arg$1;

   private Block$$Lambda(ImmutableMap var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object apply(Object var1) {
      return this.arg$1.get((BlockState)var1);
   }
}
