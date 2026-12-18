package net.minecraft.world.level.levelgen.structure.templatesystem.rule.blockentity;

import com.mojang.serialization.MapCodec;

// $VF: synthetic class
final class RuleBlockEntityModifierType$$Lambda implements RuleBlockEntityModifierType {
   private final MapCodec arg$1;

   private RuleBlockEntityModifierType$$Lambda(MapCodec var1) {
      this.arg$1 = var1;
   }

   @Override
   public MapCodec codec() {
      return RuleBlockEntityModifierType.lambda$register$0(this.arg$1);
   }
}
