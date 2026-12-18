package net.minecraft.world.level.levelgen.structure.templatesystem;

import com.mojang.serialization.MapCodec;

// $VF: synthetic class
final class PosRuleTestType$$Lambda implements PosRuleTestType {
   private final MapCodec arg$1;

   private PosRuleTestType$$Lambda(MapCodec var1) {
      this.arg$1 = var1;
   }

   @Override
   public MapCodec codec() {
      return PosRuleTestType.lambda$register$0(this.arg$1);
   }
}
