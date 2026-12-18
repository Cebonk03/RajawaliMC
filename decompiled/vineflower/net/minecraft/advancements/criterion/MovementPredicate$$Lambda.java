package net.minecraft.advancements.criterion;

import com.mojang.datafixers.util.Function7;

// $VF: synthetic class
final class MovementPredicate$$Lambda implements Function7 {
   private MovementPredicate$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4, Object var5, Object var6, Object var7) {
      return new MovementPredicate(
         (MinMaxBounds.Doubles)var1,
         (MinMaxBounds.Doubles)var2,
         (MinMaxBounds.Doubles)var3,
         (MinMaxBounds.Doubles)var4,
         (MinMaxBounds.Doubles)var5,
         (MinMaxBounds.Doubles)var6,
         (MinMaxBounds.Doubles)var7
      );
   }
}
