package net.minecraft.world.level.block;

import com.mojang.datafixers.util.Function3;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.block.state.BlockBehaviour;

// $VF: synthetic class
final class ChestBlock$$Lambda implements Function3 {
   private ChestBlock$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3) {
      return ChestBlock.lambda$static$1((SoundEvent)var1, (SoundEvent)var2, (BlockBehaviour.Properties)var3);
   }
}
