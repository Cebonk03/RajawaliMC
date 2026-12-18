package net.minecraft.world.level.block;

import com.mojang.datafixers.util.Function4;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.block.state.BlockBehaviour;

// $VF: synthetic class
final class WeatheringCopperChestBlock$$Lambda implements Function4 {
   private WeatheringCopperChestBlock$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4) {
      return new WeatheringCopperChestBlock((WeatheringCopper.WeatherState)var1, (SoundEvent)var2, (SoundEvent)var3, (BlockBehaviour.Properties)var4);
   }
}
