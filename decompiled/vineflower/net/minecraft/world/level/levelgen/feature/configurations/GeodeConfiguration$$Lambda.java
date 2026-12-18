package net.minecraft.world.level.levelgen.feature.configurations;

import com.mojang.datafixers.util.Function13;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.levelgen.GeodeBlockSettings;
import net.minecraft.world.level.levelgen.GeodeCrackSettings;
import net.minecraft.world.level.levelgen.GeodeLayerSettings;

// $VF: synthetic class
final class GeodeConfiguration$$Lambda implements Function13 {
   private GeodeConfiguration$$Lambda() {
   }

   @Override
   public Object apply(
      Object var1,
      Object var2,
      Object var3,
      Object var4,
      Object var5,
      Object var6,
      Object var7,
      Object var8,
      Object var9,
      Object var10,
      Object var11,
      Object var12,
      Object var13
   ) {
      return new GeodeConfiguration(
         (GeodeBlockSettings)var1,
         (GeodeLayerSettings)var2,
         (GeodeCrackSettings)var3,
         (Double)var4,
         (Double)var5,
         (Boolean)var6,
         (IntProvider)var7,
         (IntProvider)var8,
         (IntProvider)var9,
         (Integer)var10,
         (Integer)var11,
         (Double)var12,
         (Integer)var13
      );
   }
}
