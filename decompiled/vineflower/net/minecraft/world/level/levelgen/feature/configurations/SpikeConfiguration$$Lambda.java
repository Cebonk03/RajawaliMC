package net.minecraft.world.level.levelgen.feature.configurations;

import com.mojang.datafixers.util.Function3;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.feature.SpikeFeature;

// $VF: synthetic class
final class SpikeConfiguration$$Lambda implements Function3 {
   private SpikeConfiguration$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3) {
      return new SpikeConfiguration((Boolean)var1, (List<SpikeFeature.EndSpike>)var2, (Optional<BlockPos>)var3);
   }
}
