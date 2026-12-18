package net.minecraft.world.level.levelgen.placement;

import com.mojang.serialization.MapCodec;

// $VF: synthetic class
final class PlacementModifierType$$Lambda implements PlacementModifierType {
   private final MapCodec arg$1;

   private PlacementModifierType$$Lambda(MapCodec var1) {
      this.arg$1 = var1;
   }

   @Override
   public MapCodec codec() {
      return PlacementModifierType.lambda$register$0(this.arg$1);
   }
}
