package net.minecraft.world.level.levelgen.feature.stateproviders;

import com.mojang.datafixers.util.Function4;
import java.util.List;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.synth.NormalNoise;

// $VF: synthetic class
final class NoiseProvider$$Lambda implements Function4 {
   private NoiseProvider$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4) {
      return new NoiseProvider((Long)var1, (NormalNoise.NoiseParameters)var2, (Float)var3, (List<BlockState>)var4);
   }
}
