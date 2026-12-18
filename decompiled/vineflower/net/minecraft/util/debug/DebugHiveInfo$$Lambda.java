package net.minecraft.util.debug;

import com.mojang.datafixers.util.Function4;
import net.minecraft.world.level.block.Block;

// $VF: synthetic class
final class DebugHiveInfo$$Lambda implements Function4 {
   private DebugHiveInfo$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4) {
      return new DebugHiveInfo((Block)var1, (Integer)var2, (Integer)var3, (Boolean)var4);
   }
}
