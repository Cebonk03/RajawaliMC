package net.minecraft.advancements.criterion;

import com.mojang.datafixers.util.Function4;
import java.util.Optional;

// $VF: synthetic class
final class MobEffectsPredicate$MobEffectInstancePredicate$$Lambda implements Function4 {
   private MobEffectsPredicate$MobEffectInstancePredicate$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4) {
      return new MobEffectsPredicate.MobEffectInstancePredicate(
         (MinMaxBounds.Ints)var1, (MinMaxBounds.Ints)var2, (Optional<Boolean>)var3, (Optional<Boolean>)var4
      );
   }
}
