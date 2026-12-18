package net.minecraft.world.level.levelgen.feature.configurations;

import com.mojang.datafixers.util.Function3;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;

// $VF: synthetic class
final class NetherForestVegetationConfig$$Lambda implements Function3 {
   private NetherForestVegetationConfig$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3) {
      return new NetherForestVegetationConfig((BlockStateProvider)var1, (Integer)var2, (Integer)var3);
   }
}
