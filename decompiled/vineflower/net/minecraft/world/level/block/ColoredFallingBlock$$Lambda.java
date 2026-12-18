package net.minecraft.world.level.block;

import java.util.function.BiFunction;
import net.minecraft.util.ColorRGBA;
import net.minecraft.world.level.block.state.BlockBehaviour;

// $VF: synthetic class
final class ColoredFallingBlock$$Lambda implements BiFunction {
   private ColoredFallingBlock$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new ColoredFallingBlock((ColorRGBA)var1, (BlockBehaviour.Properties)var2);
   }
}
