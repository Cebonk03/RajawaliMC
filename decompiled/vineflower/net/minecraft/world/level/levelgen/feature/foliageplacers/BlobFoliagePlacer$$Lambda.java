package net.minecraft.world.level.levelgen.feature.foliageplacers;

import com.mojang.datafixers.util.Function3;
import net.minecraft.util.valueproviders.IntProvider;

// $VF: synthetic class
final class BlobFoliagePlacer$$Lambda implements Function3 {
   private BlobFoliagePlacer$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3) {
      return new BlobFoliagePlacer((IntProvider)var1, (IntProvider)var2, (Integer)var3);
   }
}
