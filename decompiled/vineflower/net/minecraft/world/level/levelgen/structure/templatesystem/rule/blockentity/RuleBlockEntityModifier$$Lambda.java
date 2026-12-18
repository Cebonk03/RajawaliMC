package net.minecraft.world.level.levelgen.structure.templatesystem.rule.blockentity;

import java.util.function.Function;

// $VF: synthetic class
final class RuleBlockEntityModifier$$Lambda implements Function {
   private RuleBlockEntityModifier$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return ((RuleBlockEntityModifierType)var1).codec();
   }
}
