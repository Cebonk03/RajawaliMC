package net.minecraft.world.level.levelgen.carver;

import com.mojang.datafixers.util.Function6;
import net.minecraft.util.valueproviders.FloatProvider;

// $VF: synthetic class
final class CanyonCarverConfiguration$CanyonShapeConfiguration$$Lambda implements Function6 {
   private CanyonCarverConfiguration$CanyonShapeConfiguration$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4, Object var5, Object var6) {
      return new CanyonCarverConfiguration.CanyonShapeConfiguration(
         (FloatProvider)var1, (FloatProvider)var2, (Integer)var3, (FloatProvider)var4, (Float)var5, (Float)var6
      );
   }
}
