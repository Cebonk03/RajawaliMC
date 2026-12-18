package net.minecraft.world.level.levelgen.blockpredicates;

import java.util.function.BiFunction;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;

// $VF: synthetic class
final class HasSturdyFacePredicate$$Lambda implements BiFunction {
   private HasSturdyFacePredicate$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new HasSturdyFacePredicate((Vec3i)var1, (Direction)var2);
   }
}
