package net.minecraft.world.level.levelgen.structure.templatesystem;

import com.mojang.serialization.MapCodec;

// $VF: synthetic class
final class StructureProcessorType$$Lambda implements StructureProcessorType {
   private final MapCodec arg$1;

   private StructureProcessorType$$Lambda(MapCodec var1) {
      this.arg$1 = var1;
   }

   @Override
   public MapCodec codec() {
      return StructureProcessorType.lambda$register$0(this.arg$1);
   }
}
