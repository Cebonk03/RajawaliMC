package net.minecraft.world.level.biome;

import com.mojang.datafixers.util.Function7;

// $VF: synthetic class
final class Climate$ParameterPoint$$Lambda implements Function7 {
   private Climate$ParameterPoint$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4, Object var5, Object var6, Object var7) {
      return new Climate.ParameterPoint(
         (Climate.Parameter)var1,
         (Climate.Parameter)var2,
         (Climate.Parameter)var3,
         (Climate.Parameter)var4,
         (Climate.Parameter)var5,
         (Climate.Parameter)var6,
         (Long)var7
      );
   }
}
