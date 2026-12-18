package net.minecraft.world.level.levelgen.structure.templatesystem;

import com.mojang.serialization.MapCodec;

// $VF: synthetic class
final class RuleTestType$$Lambda implements RuleTestType {
   private final MapCodec arg$1;

   private RuleTestType$$Lambda(MapCodec var1) {
      this.arg$1 = var1;
   }

   @Override
   public MapCodec codec() {
      return RuleTestType.lambda$register$0(this.arg$1);
   }
}
