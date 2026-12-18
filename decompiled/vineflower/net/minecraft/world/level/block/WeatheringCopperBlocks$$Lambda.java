package net.minecraft.world.level.block;

import java.util.function.Function;
import net.minecraft.world.level.block.state.BlockBehaviour;

// $VF: synthetic class
final class WeatheringCopperBlocks$$Lambda implements Function {
   private final Function arg$1;

   private WeatheringCopperBlocks$$Lambda(Function var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object apply(Object var1) {
      return this.arg$1.apply((BlockBehaviour.Properties)var1);
   }
}
