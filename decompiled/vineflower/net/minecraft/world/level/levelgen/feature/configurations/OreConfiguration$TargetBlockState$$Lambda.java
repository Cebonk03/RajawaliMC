package net.minecraft.world.level.levelgen.feature.configurations;

import java.util.function.BiFunction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.RuleTest;

// $VF: synthetic class
final class OreConfiguration$TargetBlockState$$Lambda implements BiFunction {
   private OreConfiguration$TargetBlockState$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new OreConfiguration.TargetBlockState((RuleTest)var1, (BlockState)var2);
   }
}
