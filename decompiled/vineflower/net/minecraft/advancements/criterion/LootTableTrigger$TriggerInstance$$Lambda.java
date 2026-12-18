package net.minecraft.advancements.criterion;

import java.util.Optional;
import java.util.function.BiFunction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.storage.loot.LootTable;

// $VF: synthetic class
final class LootTableTrigger$TriggerInstance$$Lambda implements BiFunction {
   private LootTableTrigger$TriggerInstance$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new LootTableTrigger.TriggerInstance((Optional<ContextAwarePredicate>)var1, (ResourceKey<LootTable>)var2);
   }
}
