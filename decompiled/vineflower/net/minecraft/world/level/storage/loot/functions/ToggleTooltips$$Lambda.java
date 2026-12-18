package net.minecraft.world.level.storage.loot.functions;

import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

// $VF: synthetic class
final class ToggleTooltips$$Lambda implements BiFunction {
   private ToggleTooltips$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new ToggleTooltips((List<LootItemCondition>)var1, (Map<DataComponentType<?>, Boolean>)var2);
   }
}
