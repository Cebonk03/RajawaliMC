package net.minecraft.world.level.levelgen.blockpredicates;

import java.util.function.Function;
import net.minecraft.core.Vec3i;

// $VF: synthetic class
final class SolidPredicate$$Lambda implements Function {
   private SolidPredicate$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return new SolidPredicate((Vec3i)var1);
   }
}
