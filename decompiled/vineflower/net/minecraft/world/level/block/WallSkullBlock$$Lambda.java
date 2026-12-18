package net.minecraft.world.level.block;

import java.util.function.BiFunction;
import net.minecraft.world.level.block.state.BlockBehaviour;

// $VF: synthetic class
final class WallSkullBlock$$Lambda implements BiFunction {
   private WallSkullBlock$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new WallSkullBlock((SkullBlock.Type)var1, (BlockBehaviour.Properties)var2);
   }
}
