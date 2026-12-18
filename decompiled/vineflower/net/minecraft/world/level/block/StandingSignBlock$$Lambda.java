package net.minecraft.world.level.block;

import java.util.function.BiFunction;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.WoodType;

// $VF: synthetic class
final class StandingSignBlock$$Lambda implements BiFunction {
   private StandingSignBlock$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new StandingSignBlock((WoodType)var1, (BlockBehaviour.Properties)var2);
   }
}
