package net.minecraft.advancements.criterion;

import com.mojang.datafixers.util.Function3;

// $VF: synthetic class
final class LocationPredicate$PositionPredicate$$Lambda implements Function3 {
   private LocationPredicate$PositionPredicate$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3) {
      return new LocationPredicate.PositionPredicate((MinMaxBounds.Doubles)var1, (MinMaxBounds.Doubles)var2, (MinMaxBounds.Doubles)var3);
   }
}
