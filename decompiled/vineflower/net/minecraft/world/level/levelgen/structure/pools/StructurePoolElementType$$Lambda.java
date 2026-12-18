package net.minecraft.world.level.levelgen.structure.pools;

import com.mojang.serialization.MapCodec;

// $VF: synthetic class
final class StructurePoolElementType$$Lambda implements StructurePoolElementType {
   private final MapCodec arg$1;

   private StructurePoolElementType$$Lambda(MapCodec var1) {
      this.arg$1 = var1;
   }

   @Override
   public MapCodec codec() {
      return StructurePoolElementType.lambda$register$0(this.arg$1);
   }
}
