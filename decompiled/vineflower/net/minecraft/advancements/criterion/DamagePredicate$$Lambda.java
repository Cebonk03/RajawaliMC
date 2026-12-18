package net.minecraft.advancements.criterion;

import com.mojang.datafixers.util.Function5;
import java.util.Optional;

// $VF: synthetic class
final class DamagePredicate$$Lambda implements Function5 {
   private DamagePredicate$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4, Object var5) {
      return new DamagePredicate(
         (MinMaxBounds.Doubles)var1,
         (MinMaxBounds.Doubles)var2,
         (Optional<EntityPredicate>)var3,
         (Optional<Boolean>)var4,
         (Optional<DamageSourcePredicate>)var5
      );
   }
}
