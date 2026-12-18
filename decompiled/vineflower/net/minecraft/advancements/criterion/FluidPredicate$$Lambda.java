package net.minecraft.advancements.criterion;

import java.util.Optional;
import java.util.function.BiFunction;
import net.minecraft.core.HolderSet;
import net.minecraft.world.level.material.Fluid;

// $VF: synthetic class
final class FluidPredicate$$Lambda implements BiFunction {
   private FluidPredicate$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new FluidPredicate((Optional<HolderSet<Fluid>>)var1, (Optional<StatePropertiesPredicate>)var2);
   }
}
