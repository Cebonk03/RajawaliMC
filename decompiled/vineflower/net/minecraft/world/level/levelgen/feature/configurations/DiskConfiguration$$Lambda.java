package net.minecraft.world.level.levelgen.feature.configurations;

import com.mojang.datafixers.util.Function4;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.feature.stateproviders.RuleBasedBlockStateProvider;

// $VF: synthetic class
final class DiskConfiguration$$Lambda implements Function4 {
   private DiskConfiguration$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4) {
      return new DiskConfiguration((RuleBasedBlockStateProvider)var1, (BlockPredicate)var2, (IntProvider)var3, (Integer)var4);
   }
}
