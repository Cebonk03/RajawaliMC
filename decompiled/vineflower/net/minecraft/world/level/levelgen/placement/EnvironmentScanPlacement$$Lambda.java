package net.minecraft.world.level.levelgen.placement;

import com.mojang.datafixers.util.Function4;
import net.minecraft.core.Direction;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;

// $VF: synthetic class
final class EnvironmentScanPlacement$$Lambda implements Function4 {
   private EnvironmentScanPlacement$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4) {
      return new EnvironmentScanPlacement((Direction)var1, (BlockPredicate)var2, (BlockPredicate)var3, (Integer)var4);
   }
}
