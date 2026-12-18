package net.minecraft.world.level.levelgen.blockpredicates;

import java.util.function.BiFunction;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.block.state.BlockState;

// $VF: synthetic class
final class WouldSurvivePredicate$$Lambda implements BiFunction {
   private WouldSurvivePredicate$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new WouldSurvivePredicate((Vec3i)var1, (BlockState)var2);
   }
}
