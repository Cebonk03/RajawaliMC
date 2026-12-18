package net.minecraft.world.level.storage.loot.predicates;

import java.util.Optional;
import java.util.function.BiFunction;
import net.minecraft.advancements.criterion.EntityPredicate;
import net.minecraft.world.level.storage.loot.LootContext;

// $VF: synthetic class
final class LootItemEntityPropertyCondition$$Lambda implements BiFunction {
   private LootItemEntityPropertyCondition$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new LootItemEntityPropertyCondition((Optional<EntityPredicate>)var1, (LootContext.EntityTarget)var2);
   }
}
