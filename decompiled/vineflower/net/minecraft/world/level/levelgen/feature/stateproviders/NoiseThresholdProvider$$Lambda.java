package net.minecraft.world.level.levelgen.feature.stateproviders;

import com.mojang.datafixers.util.Function8;
import java.util.List;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.synth.NormalNoise;

// $VF: synthetic class
final class NoiseThresholdProvider$$Lambda implements Function8 {
   private NoiseThresholdProvider$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4, Object var5, Object var6, Object var7, Object var8) {
      return new NoiseThresholdProvider(
         (Long)var1, (NormalNoise.NoiseParameters)var2, (Float)var3, (Float)var4, (Float)var5, (BlockState)var6, (List<BlockState>)var7, (List<BlockState>)var8
      );
   }
}
