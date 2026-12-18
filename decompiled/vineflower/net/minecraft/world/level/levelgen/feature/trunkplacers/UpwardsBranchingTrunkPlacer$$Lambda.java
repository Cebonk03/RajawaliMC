package net.minecraft.world.level.levelgen.feature.trunkplacers;

import com.mojang.datafixers.util.Function7;
import net.minecraft.core.HolderSet;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.block.Block;

// $VF: synthetic class
final class UpwardsBranchingTrunkPlacer$$Lambda implements Function7 {
   private UpwardsBranchingTrunkPlacer$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4, Object var5, Object var6, Object var7) {
      return new UpwardsBranchingTrunkPlacer(
         (Integer)var1, (Integer)var2, (Integer)var3, (IntProvider)var4, (Float)var5, (IntProvider)var6, (HolderSet<Block>)var7
      );
   }
}
