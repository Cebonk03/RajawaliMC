package net.minecraft.world.item.component;

import java.util.Optional;
import java.util.function.BiFunction;
import net.minecraft.resources.Identifier;

// $VF: synthetic class
final class UseCooldown$$Lambda implements BiFunction {
   private UseCooldown$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new UseCooldown((Float)var1, (Optional<Identifier>)var2);
   }
}
