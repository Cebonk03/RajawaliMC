package net.minecraft.world.level.levelgen.carver;

import com.mojang.datafixers.util.Function4;
import net.minecraft.util.valueproviders.FloatProvider;

// $VF: synthetic class
final class CaveCarverConfiguration$$Lambda implements Function4 {
   private CaveCarverConfiguration$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4) {
      return new CaveCarverConfiguration((CarverConfiguration)var1, (FloatProvider)var2, (FloatProvider)var3, (FloatProvider)var4);
   }
}
