package net.minecraft.world.level.levelgen.feature.configurations;

import com.mojang.datafixers.util.Function3;
import java.util.List;

// $VF: synthetic class
final class OreConfiguration$$Lambda implements Function3 {
   private OreConfiguration$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3) {
      return new OreConfiguration((List<OreConfiguration.TargetBlockState>)var1, (Integer)var2, (Float)var3);
   }
}
