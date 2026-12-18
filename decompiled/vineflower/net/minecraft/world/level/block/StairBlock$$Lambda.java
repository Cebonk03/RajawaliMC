package net.minecraft.world.level.block;

import java.util.function.BiFunction;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

// $VF: synthetic class
final class StairBlock$$Lambda implements BiFunction {
   private StairBlock$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new StairBlock((BlockState)var1, (BlockBehaviour.Properties)var2);
   }
}
