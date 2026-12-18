package net.minecraft.world.level.storage.loot.functions;

import java.util.List;
import java.util.function.BiFunction;
import net.minecraft.world.level.storage.loot.LootContextArg;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

// $VF: synthetic class
final class CopyNameFunction$$Lambda implements BiFunction {
   private CopyNameFunction$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new CopyNameFunction((List<LootItemCondition>)var1, (LootContextArg<?>)var2);
   }
}
