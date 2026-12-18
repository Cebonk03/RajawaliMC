package net.minecraft.world.level.levelgen.feature;

import java.util.function.BiFunction;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;

// $VF: synthetic class
final class LakeFeature$Configuration$$Lambda implements BiFunction {
   private LakeFeature$Configuration$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new LakeFeature.Configuration((BlockStateProvider)var1, (BlockStateProvider)var2);
   }
}
