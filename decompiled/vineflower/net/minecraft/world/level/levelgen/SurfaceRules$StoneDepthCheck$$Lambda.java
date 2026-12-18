package net.minecraft.world.level.levelgen;

import com.mojang.datafixers.util.Function4;
import net.minecraft.world.level.levelgen.placement.CaveSurface;

// $VF: synthetic class
final class SurfaceRules$StoneDepthCheck$$Lambda implements Function4 {
   private SurfaceRules$StoneDepthCheck$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4) {
      return new SurfaceRules.StoneDepthCheck((Integer)var1, (Boolean)var2, (Integer)var3, (CaveSurface)var4);
   }
}
