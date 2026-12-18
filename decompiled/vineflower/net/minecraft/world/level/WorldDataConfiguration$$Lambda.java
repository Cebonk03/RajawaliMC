package net.minecraft.world.level;

import java.util.function.BiFunction;
import net.minecraft.world.flag.FeatureFlagSet;

// $VF: synthetic class
final class WorldDataConfiguration$$Lambda implements BiFunction {
   private WorldDataConfiguration$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new WorldDataConfiguration((DataPackConfig)var1, (FeatureFlagSet)var2);
   }
}
