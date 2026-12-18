package net.minecraft.world.level.levelgen.placement;

import java.util.function.Function;

// $VF: synthetic class
final class PlacementModifier$$Lambda implements Function {
   private PlacementModifier$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return ((PlacementModifierType)var1).codec();
   }
}
