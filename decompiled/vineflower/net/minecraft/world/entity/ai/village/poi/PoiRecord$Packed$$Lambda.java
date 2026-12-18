package net.minecraft.world.entity.ai.village.poi;

import com.mojang.datafixers.util.Function3;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;

// $VF: synthetic class
final class PoiRecord$Packed$$Lambda implements Function3 {
   private PoiRecord$Packed$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3) {
      return new PoiRecord.Packed((BlockPos)var1, (Holder<PoiType>)var2, (Integer)var3);
   }
}
