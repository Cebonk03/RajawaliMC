package net.minecraft.world.level.levelgen.feature.configurations;

import com.mojang.datafixers.util.Function4;
import java.util.List;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecorator;

// $VF: synthetic class
final class FallenTreeConfiguration$$Lambda implements Function4 {
   private FallenTreeConfiguration$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4) {
      return new FallenTreeConfiguration((BlockStateProvider)var1, (IntProvider)var2, (List<TreeDecorator>)var3, (List<TreeDecorator>)var4);
   }
}
