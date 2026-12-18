package net.minecraft.world.level.levelgen.feature.trunkplacers;

import com.mojang.datafixers.util.Function7;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.util.valueproviders.UniformInt;

// $VF: synthetic class
final class CherryTrunkPlacer$$Lambda implements Function7 {
   private CherryTrunkPlacer$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4, Object var5, Object var6, Object var7) {
      return new CherryTrunkPlacer((Integer)var1, (Integer)var2, (Integer)var3, (IntProvider)var4, (IntProvider)var5, (UniformInt)var6, (IntProvider)var7);
   }
}
