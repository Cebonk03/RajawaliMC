package net.minecraft.world.level.block;

import java.util.function.BiFunction;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.block.state.BlockBehaviour;

// $VF: synthetic class
final class SaplingBlock$$Lambda implements BiFunction {
   private SaplingBlock$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new SaplingBlock((TreeGrower)var1, (BlockBehaviour.Properties)var2);
   }
}
