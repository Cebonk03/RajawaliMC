package net.minecraft.world.level.block;

import java.util.function.Predicate;
import net.minecraft.core.Direction;

// $VF: synthetic class
final class MultifaceBlock$$Lambda implements Predicate {
   private final MultifaceBlock arg$1;

   private MultifaceBlock$$Lambda(MultifaceBlock var1) {
      this.arg$1 = var1;
   }

   @Override
   public boolean test(Object var1) {
      return this.arg$1.isFaceSupported((Direction)var1);
   }
}
