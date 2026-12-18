package net.minecraft.world.level.levelgen.structure.templatesystem;

import com.mojang.datafixers.util.Function5;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.rule.blockentity.RuleBlockEntityModifier;

// $VF: synthetic class
final class ProcessorRule$$Lambda implements Function5 {
   private ProcessorRule$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4, Object var5) {
      return new ProcessorRule((RuleTest)var1, (RuleTest)var2, (PosRuleTest)var3, (BlockState)var4, (RuleBlockEntityModifier)var5);
   }
}
