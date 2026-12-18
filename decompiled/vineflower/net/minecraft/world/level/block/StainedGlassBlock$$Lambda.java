package net.minecraft.world.level.block;

import java.util.function.BiFunction;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.state.BlockBehaviour;

// $VF: synthetic class
final class StainedGlassBlock$$Lambda implements BiFunction {
   private StainedGlassBlock$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new StainedGlassBlock((DyeColor)var1, (BlockBehaviour.Properties)var2);
   }
}
