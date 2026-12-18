package net.minecraft.world.level.levelgen.structure;

import com.mojang.serialization.MapCodec;

// $VF: synthetic class
final class StructureType$$Lambda implements StructureType {
   private final MapCodec arg$1;

   private StructureType$$Lambda(MapCodec var1) {
      this.arg$1 = var1;
   }

   @Override
   public MapCodec codec() {
      return StructureType.lambda$register$0(this.arg$1);
   }
}
