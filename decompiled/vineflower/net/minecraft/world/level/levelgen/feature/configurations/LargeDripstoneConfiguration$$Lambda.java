package net.minecraft.world.level.levelgen.feature.configurations;

import com.mojang.datafixers.util.Function9;
import net.minecraft.util.valueproviders.FloatProvider;
import net.minecraft.util.valueproviders.IntProvider;

// $VF: synthetic class
final class LargeDripstoneConfiguration$$Lambda implements Function9 {
   private LargeDripstoneConfiguration$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4, Object var5, Object var6, Object var7, Object var8, Object var9) {
      return new LargeDripstoneConfiguration(
         (Integer)var1,
         (IntProvider)var2,
         (FloatProvider)var3,
         (Float)var4,
         (FloatProvider)var5,
         (FloatProvider)var6,
         (FloatProvider)var7,
         (Integer)var8,
         (Float)var9
      );
   }
}
