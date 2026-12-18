package net.minecraft.world.level.storage.loot.functions;

import java.util.List;
import java.util.function.Function;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

// $VF: synthetic class
final class SmeltItemFunction$$Lambda implements Function {
   private SmeltItemFunction$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return new SmeltItemFunction((List<LootItemCondition>)var1);
   }
}
