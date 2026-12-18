package net.minecraft.world.level.levelgen.blockpredicates;

import com.mojang.serialization.MapCodec;

// $VF: synthetic class
final class BlockPredicateType$$Lambda implements BlockPredicateType {
   private final MapCodec arg$1;

   private BlockPredicateType$$Lambda(MapCodec var1) {
      this.arg$1 = var1;
   }

   @Override
   public MapCodec codec() {
      return BlockPredicateType.lambda$register$0(this.arg$1);
   }
}
