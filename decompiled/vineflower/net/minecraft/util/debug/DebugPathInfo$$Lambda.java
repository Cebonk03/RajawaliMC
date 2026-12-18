package net.minecraft.util.debug;

import java.util.function.BiFunction;
import net.minecraft.world.level.pathfinder.Path;

// $VF: synthetic class
final class DebugPathInfo$$Lambda implements BiFunction {
   private DebugPathInfo$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new DebugPathInfo((Path)var1, (Float)var2);
   }
}
