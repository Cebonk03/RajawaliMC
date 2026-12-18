package net.minecraft.world.level.storage.loot.predicates;

import java.util.Optional;
import java.util.function.BiFunction;
import net.minecraft.advancements.criterion.LocationPredicate;
import net.minecraft.core.BlockPos;

// $VF: synthetic class
final class LocationCheck$$Lambda implements BiFunction {
   private LocationCheck$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new LocationCheck((Optional<LocationPredicate>)var1, (BlockPos)var2);
   }
}
