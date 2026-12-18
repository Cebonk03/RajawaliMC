package net.minecraft.advancements.criterion;

import java.util.function.Function;
import net.minecraft.stats.StatType;

// $VF: synthetic class
final class PlayerPredicate$StatMatcher$$Lambda implements Function {
   private PlayerPredicate$StatMatcher$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return PlayerPredicate.StatMatcher.createTypedCodec((StatType)var1);
   }
}
