package net.minecraft.world.level.block;

import java.util.function.BiFunction;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.FlowingFluid;

// $VF: synthetic class
final class LiquidBlock$$Lambda implements BiFunction {
   private LiquidBlock$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new LiquidBlock((FlowingFluid)var1, (BlockBehaviour.Properties)var2);
   }
}
