package net.minecraft.world.level.storage.loot.predicates;

import java.util.Optional;
import java.util.function.BiFunction;

// $VF: synthetic class
final class WeatherCheck$$Lambda implements BiFunction {
   private WeatherCheck$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new WeatherCheck((Optional<Boolean>)var1, (Optional<Boolean>)var2);
   }
}
