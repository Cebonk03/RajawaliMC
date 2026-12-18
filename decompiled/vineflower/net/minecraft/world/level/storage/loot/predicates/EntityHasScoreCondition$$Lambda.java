package net.minecraft.world.level.storage.loot.predicates;

import java.util.Map;
import java.util.function.BiFunction;
import net.minecraft.world.level.storage.loot.IntRange;
import net.minecraft.world.level.storage.loot.LootContext;

// $VF: synthetic class
final class EntityHasScoreCondition$$Lambda implements BiFunction {
   private EntityHasScoreCondition$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new EntityHasScoreCondition((Map<String, IntRange>)var1, (LootContext.EntityTarget)var2);
   }
}
