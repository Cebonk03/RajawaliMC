package net.minecraft.world.level.levelgen.feature.configurations;

import com.mojang.datafixers.util.Function4;
import java.util.List;
import net.minecraft.core.Direction;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;

// $VF: synthetic class
final class BlockColumnConfiguration$$Lambda implements Function4 {
   private BlockColumnConfiguration$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4) {
      return new BlockColumnConfiguration((List<BlockColumnConfiguration.Layer>)var1, (Direction)var2, (BlockPredicate)var3, (Boolean)var4);
   }
}
