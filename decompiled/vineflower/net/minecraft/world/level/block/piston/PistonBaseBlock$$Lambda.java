package net.minecraft.world.level.block.piston;

import java.util.function.BiFunction;
import net.minecraft.world.level.block.state.BlockBehaviour;

// $VF: synthetic class
final class PistonBaseBlock$$Lambda implements BiFunction {
   private PistonBaseBlock$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new PistonBaseBlock((Boolean)var1, (BlockBehaviour.Properties)var2);
   }
}
