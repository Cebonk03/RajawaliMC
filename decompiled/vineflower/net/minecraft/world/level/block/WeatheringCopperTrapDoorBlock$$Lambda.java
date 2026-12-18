package net.minecraft.world.level.block;

import com.mojang.datafixers.util.Function3;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockSetType;

// $VF: synthetic class
final class WeatheringCopperTrapDoorBlock$$Lambda implements Function3 {
   private WeatheringCopperTrapDoorBlock$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3) {
      return new WeatheringCopperTrapDoorBlock((BlockSetType)var1, (WeatheringCopper.WeatherState)var2, (BlockBehaviour.Properties)var3);
   }
}
