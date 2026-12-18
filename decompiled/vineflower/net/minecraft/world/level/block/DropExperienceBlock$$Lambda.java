package net.minecraft.world.level.block;

import java.util.function.BiFunction;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.block.state.BlockBehaviour;

// $VF: synthetic class
final class DropExperienceBlock$$Lambda implements BiFunction {
   private DropExperienceBlock$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new DropExperienceBlock((IntProvider)var1, (BlockBehaviour.Properties)var2);
   }
}
