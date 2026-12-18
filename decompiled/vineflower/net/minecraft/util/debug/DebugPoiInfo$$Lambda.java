package net.minecraft.util.debug;

import com.mojang.datafixers.util.Function3;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.ai.village.poi.PoiType;

// $VF: synthetic class
final class DebugPoiInfo$$Lambda implements Function3 {
   private DebugPoiInfo$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3) {
      return new DebugPoiInfo((BlockPos)var1, (Holder<PoiType>)var2, (Integer)var3);
   }
}
