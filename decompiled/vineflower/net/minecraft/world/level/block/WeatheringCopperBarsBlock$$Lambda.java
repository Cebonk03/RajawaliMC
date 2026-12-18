package net.minecraft.world.level.block;

import java.util.function.BiFunction;
import net.minecraft.world.level.block.state.BlockBehaviour;

// $VF: synthetic class
final class WeatheringCopperBarsBlock$$Lambda implements BiFunction {
   private WeatheringCopperBarsBlock$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new WeatheringCopperBarsBlock((WeatheringCopper.WeatherState)var1, (BlockBehaviour.Properties)var2);
   }
}
