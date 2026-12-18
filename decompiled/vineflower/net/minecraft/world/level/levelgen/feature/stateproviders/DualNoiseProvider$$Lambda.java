package net.minecraft.world.level.levelgen.feature.stateproviders;

import com.mojang.datafixers.util.Function7;
import java.util.List;
import net.minecraft.util.InclusiveRange;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.synth.NormalNoise;

// $VF: synthetic class
final class DualNoiseProvider$$Lambda implements Function7 {
   private DualNoiseProvider$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4, Object var5, Object var6, Object var7) {
      return new DualNoiseProvider(
         (InclusiveRange<Integer>)var1,
         (NormalNoise.NoiseParameters)var2,
         (Float)var3,
         (Long)var4,
         (NormalNoise.NoiseParameters)var5,
         (Float)var6,
         (List<BlockState>)var7
      );
   }
}
