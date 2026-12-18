package net.minecraft.world.level.levelgen.feature.configurations;

import com.mojang.datafixers.util.Function10;
import java.util.List;
import java.util.Optional;
import net.minecraft.world.level.levelgen.feature.featuresize.FeatureSize;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;
import net.minecraft.world.level.levelgen.feature.rootplacers.RootPlacer;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecorator;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacer;

// $VF: synthetic class
final class TreeConfiguration$$Lambda implements Function10 {
   private TreeConfiguration$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4, Object var5, Object var6, Object var7, Object var8, Object var9, Object var10) {
      return new TreeConfiguration(
         (BlockStateProvider)var1,
         (TrunkPlacer)var2,
         (BlockStateProvider)var3,
         (FoliagePlacer)var4,
         (Optional<RootPlacer>)var5,
         (BlockStateProvider)var6,
         (FeatureSize)var7,
         (List<TreeDecorator>)var8,
         (Boolean)var9,
         (Boolean)var10
      );
   }
}
