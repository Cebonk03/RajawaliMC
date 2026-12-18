package net.minecraft.world.level.levelgen.feature.configurations;

import com.mojang.datafixers.util.Function11;
import net.minecraft.util.valueproviders.FloatProvider;
import net.minecraft.util.valueproviders.IntProvider;

// $VF: synthetic class
final class DripstoneClusterConfiguration$$Lambda implements Function11 {
   private DripstoneClusterConfiguration$$Lambda() {
   }

   @Override
   public Object apply(
      Object var1, Object var2, Object var3, Object var4, Object var5, Object var6, Object var7, Object var8, Object var9, Object var10, Object var11
   ) {
      return new DripstoneClusterConfiguration(
         (Integer)var1,
         (IntProvider)var2,
         (IntProvider)var3,
         (Integer)var4,
         (Integer)var5,
         (IntProvider)var6,
         (FloatProvider)var7,
         (FloatProvider)var8,
         (Float)var9,
         (Integer)var10,
         (Integer)var11
      );
   }
}
