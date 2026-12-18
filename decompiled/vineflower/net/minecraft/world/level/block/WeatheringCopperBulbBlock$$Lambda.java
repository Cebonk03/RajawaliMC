package net.minecraft.world.level.block;

import java.util.function.BiFunction;
import net.minecraft.world.level.block.state.BlockBehaviour;

// $VF: synthetic class
final class WeatheringCopperBulbBlock$$Lambda implements BiFunction {
   private WeatheringCopperBulbBlock$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new WeatheringCopperBulbBlock((WeatheringCopper.WeatherState)var1, (BlockBehaviour.Properties)var2);
   }
}
