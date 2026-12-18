package net.minecraft.world.level.storage.loot.predicates;

import java.util.Optional;
import java.util.function.BiFunction;
import net.minecraft.world.level.storage.loot.IntRange;

// $VF: synthetic class
final class TimeCheck$$Lambda implements BiFunction {
   private TimeCheck$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new TimeCheck((Optional<Long>)var1, (IntRange)var2);
   }
}
