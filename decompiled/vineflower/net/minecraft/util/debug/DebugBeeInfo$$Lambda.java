package net.minecraft.util.debug;

import com.mojang.datafixers.util.Function4;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;

// $VF: synthetic class
final class DebugBeeInfo$$Lambda implements Function4 {
   private DebugBeeInfo$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4) {
      return new DebugBeeInfo((Optional<BlockPos>)var1, (Optional<BlockPos>)var2, (Integer)var3, (List<BlockPos>)var4);
   }
}
