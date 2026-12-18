package net.minecraft.advancements.criterion;

import com.mojang.datafixers.util.Function5;

// $VF: synthetic class
final class DistancePredicate$$Lambda implements Function5 {
   private DistancePredicate$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4, Object var5) {
      return new DistancePredicate(
         (MinMaxBounds.Doubles)var1, (MinMaxBounds.Doubles)var2, (MinMaxBounds.Doubles)var3, (MinMaxBounds.Doubles)var4, (MinMaxBounds.Doubles)var5
      );
   }
}
