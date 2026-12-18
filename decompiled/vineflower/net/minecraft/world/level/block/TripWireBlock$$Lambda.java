package net.minecraft.world.level.block;

import java.util.function.BiFunction;
import net.minecraft.world.level.block.state.BlockBehaviour;

// $VF: synthetic class
final class TripWireBlock$$Lambda implements BiFunction {
   private TripWireBlock$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new TripWireBlock((Block)var1, (BlockBehaviour.Properties)var2);
   }
}
