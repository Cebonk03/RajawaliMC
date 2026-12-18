package net.minecraft.world.level.storage.loot.functions;

import java.util.List;
import java.util.function.BiFunction;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

// $VF: synthetic class
final class FillPlayerHead$$Lambda implements BiFunction {
   private FillPlayerHead$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new FillPlayerHead((List<LootItemCondition>)var1, (LootContext.EntityTarget)var2);
   }
}
