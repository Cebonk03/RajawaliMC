package net.minecraft.world.level.levelgen.feature.rootplacers;

import com.mojang.datafixers.util.Function6;
import net.minecraft.core.HolderSet;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;

// $VF: synthetic class
final class MangroveRootPlacement$$Lambda implements Function6 {
   private MangroveRootPlacement$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4, Object var5, Object var6) {
      return new MangroveRootPlacement((HolderSet<Block>)var1, (HolderSet<Block>)var2, (BlockStateProvider)var3, (Integer)var4, (Integer)var5, (Float)var6);
   }
}
