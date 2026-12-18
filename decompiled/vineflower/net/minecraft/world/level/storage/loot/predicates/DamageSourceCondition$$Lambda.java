package net.minecraft.world.level.storage.loot.predicates;

import java.util.Optional;
import java.util.function.Function;
import net.minecraft.advancements.criterion.DamageSourcePredicate;

// $VF: synthetic class
final class DamageSourceCondition$$Lambda implements Function {
   private DamageSourceCondition$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return new DamageSourceCondition((Optional<DamageSourcePredicate>)var1);
   }
}
