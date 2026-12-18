package net.minecraft.world.level.block;

import java.util.function.BiFunction;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.WoodType;

// $VF: synthetic class
final class WallHangingSignBlock$$Lambda implements BiFunction {
   private WallHangingSignBlock$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new WallHangingSignBlock((WoodType)var1, (BlockBehaviour.Properties)var2);
   }
}
