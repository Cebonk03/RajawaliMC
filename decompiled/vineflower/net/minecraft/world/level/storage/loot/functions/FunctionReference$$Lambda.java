package net.minecraft.world.level.storage.loot.functions;

import java.util.List;
import java.util.function.BiFunction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

// $VF: synthetic class
final class FunctionReference$$Lambda implements BiFunction {
   private FunctionReference$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new FunctionReference((List<LootItemCondition>)var1, (ResourceKey<LootItemFunction>)var2);
   }
}
