package net.minecraft.world.level.storage.loot.predicates;

import java.util.List;
import java.util.function.Function;

// $VF: synthetic class
final class AllOfCondition$$Lambda implements Function {
   private AllOfCondition$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return new AllOfCondition((List<LootItemCondition>)var1);
   }
}
