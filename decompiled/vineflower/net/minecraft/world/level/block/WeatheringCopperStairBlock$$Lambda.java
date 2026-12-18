package net.minecraft.world.level.block;

import com.mojang.datafixers.util.Function3;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

// $VF: synthetic class
final class WeatheringCopperStairBlock$$Lambda implements Function3 {
   private WeatheringCopperStairBlock$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3) {
      return new WeatheringCopperStairBlock((WeatheringCopper.WeatherState)var1, (BlockState)var2, (BlockBehaviour.Properties)var3);
   }
}
