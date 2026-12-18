package net.minecraft.world.level.levelgen.structure.templatesystem;

import java.util.function.BiFunction;
import net.minecraft.world.level.levelgen.Heightmap;

// $VF: synthetic class
final class GravityProcessor$$Lambda implements BiFunction {
   private GravityProcessor$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new GravityProcessor((Heightmap.Types)var1, (Integer)var2);
   }
}
