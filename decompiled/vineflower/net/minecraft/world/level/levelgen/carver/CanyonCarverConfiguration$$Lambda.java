package net.minecraft.world.level.levelgen.carver;

import com.mojang.datafixers.util.Function3;
import net.minecraft.util.valueproviders.FloatProvider;

// $VF: synthetic class
final class CanyonCarverConfiguration$$Lambda implements Function3 {
   private CanyonCarverConfiguration$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3) {
      return new CanyonCarverConfiguration((CarverConfiguration)var1, (FloatProvider)var2, (CanyonCarverConfiguration.CanyonShapeConfiguration)var3);
   }
}
