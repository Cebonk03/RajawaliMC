package net.minecraft.world.level.block;

import java.util.function.ToIntFunction;

// $VF: synthetic class
final class WeatheringCopper$WeatherState$$Lambda implements ToIntFunction {
   private WeatheringCopper$WeatherState$$Lambda() {
   }

   @Override
   public int applyAsInt(Object var1) {
      return ((WeatheringCopper.WeatherState)var1).ordinal();
   }
}
