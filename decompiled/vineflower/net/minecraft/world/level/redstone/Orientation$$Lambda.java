package net.minecraft.world.level.redstone;

import java.util.function.Predicate;
import net.minecraft.core.Direction;

// $VF: synthetic class
final class Orientation$$Lambda implements Predicate {
   private final Orientation arg$1;

   private Orientation$$Lambda(Orientation var1) {
      this.arg$1 = var1;
   }

   @Override
   public boolean test(Object var1) {
      return this.arg$1.lambda$new$2((Direction)var1);
   }
}
