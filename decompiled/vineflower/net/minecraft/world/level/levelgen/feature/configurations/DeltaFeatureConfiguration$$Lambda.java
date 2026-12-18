package net.minecraft.world.level.levelgen.feature.configurations;

import com.mojang.datafixers.util.Function4;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.block.state.BlockState;

// $VF: synthetic class
final class DeltaFeatureConfiguration$$Lambda implements Function4 {
   private DeltaFeatureConfiguration$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4) {
      return new DeltaFeatureConfiguration((BlockState)var1, (BlockState)var2, (IntProvider)var3, (IntProvider)var4);
   }
}
