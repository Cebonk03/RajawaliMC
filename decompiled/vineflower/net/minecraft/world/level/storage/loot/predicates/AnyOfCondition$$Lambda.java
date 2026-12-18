package net.minecraft.world.level.storage.loot.predicates;

import java.util.List;
import java.util.function.Function;

// $VF: synthetic class
final class AnyOfCondition$$Lambda implements Function {
   private AnyOfCondition$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return new AnyOfCondition((List<LootItemCondition>)var1);
   }
}
