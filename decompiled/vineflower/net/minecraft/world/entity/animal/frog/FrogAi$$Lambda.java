package net.minecraft.world.entity.animal.frog;

import java.util.function.Predicate;
import net.minecraft.world.item.ItemStack;

// $VF: synthetic class
final class FrogAi$$Lambda implements Predicate {
   private FrogAi$$Lambda() {
   }

   @Override
   public boolean test(Object var1) {
      return FrogAi.lambda$getTemptations$9((ItemStack)var1);
   }
}
