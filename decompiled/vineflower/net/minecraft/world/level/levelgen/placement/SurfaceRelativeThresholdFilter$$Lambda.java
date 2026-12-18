package net.minecraft.world.level.levelgen.placement;

import com.mojang.datafixers.util.Function3;
import net.minecraft.world.level.levelgen.Heightmap;

// $VF: synthetic class
final class SurfaceRelativeThresholdFilter$$Lambda implements Function3 {
   private SurfaceRelativeThresholdFilter$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3) {
      return new SurfaceRelativeThresholdFilter((Heightmap.Types)var1, (Integer)var2, (Integer)var3);
   }
}
