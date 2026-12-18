package net.minecraft.world.level.levelgen.structure.placement;

import com.mojang.serialization.MapCodec;

// $VF: synthetic class
final class StructurePlacementType$$Lambda implements StructurePlacementType {
   private final MapCodec arg$1;

   private StructurePlacementType$$Lambda(MapCodec var1) {
      this.arg$1 = var1;
   }

   @Override
   public MapCodec codec() {
      return StructurePlacementType.lambda$register$0(this.arg$1);
   }
}
