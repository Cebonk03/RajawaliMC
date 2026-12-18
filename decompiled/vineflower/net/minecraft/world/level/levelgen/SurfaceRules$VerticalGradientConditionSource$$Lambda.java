package net.minecraft.world.level.levelgen;

import com.mojang.datafixers.util.Function3;
import net.minecraft.resources.Identifier;

// $VF: synthetic class
final class SurfaceRules$VerticalGradientConditionSource$$Lambda implements Function3 {
   private SurfaceRules$VerticalGradientConditionSource$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3) {
      return new SurfaceRules.VerticalGradientConditionSource((Identifier)var1, (VerticalAnchor)var2, (VerticalAnchor)var3);
   }
}
