package net.minecraft.world.item.component;

import java.util.Optional;
import java.util.function.BiFunction;
import net.minecraft.core.GlobalPos;

// $VF: synthetic class
final class LodestoneTracker$$Lambda implements BiFunction {
   private LodestoneTracker$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new LodestoneTracker((Optional<GlobalPos>)var1, (Boolean)var2);
   }
}
