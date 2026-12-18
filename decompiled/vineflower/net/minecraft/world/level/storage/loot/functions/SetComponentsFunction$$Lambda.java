package net.minecraft.world.level.storage.loot.functions;

import java.util.List;
import java.util.function.BiFunction;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

// $VF: synthetic class
final class SetComponentsFunction$$Lambda implements BiFunction {
   private SetComponentsFunction$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new SetComponentsFunction((List<LootItemCondition>)var1, (DataComponentPatch)var2);
   }
}
