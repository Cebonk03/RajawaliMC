package net.minecraft.world.level.storage.loot.functions;

import java.util.List;
import java.util.function.BiFunction;
import net.minecraft.world.level.storage.loot.IntRange;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

// $VF: synthetic class
final class LimitCount$$Lambda implements BiFunction {
   private LimitCount$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new LimitCount((List<LootItemCondition>)var1, (IntRange)var2);
   }
}
