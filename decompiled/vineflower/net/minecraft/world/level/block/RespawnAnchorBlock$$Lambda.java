package net.minecraft.world.level.block;

import java.util.function.Function;
import net.minecraft.core.Vec3i;

// $VF: synthetic class
final class RespawnAnchorBlock$$Lambda implements Function {
   private RespawnAnchorBlock$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return ((Vec3i)var1).above();
   }
}
