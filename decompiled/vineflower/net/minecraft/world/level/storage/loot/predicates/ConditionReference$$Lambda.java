package net.minecraft.world.level.storage.loot.predicates;

import java.util.function.Function;
import net.minecraft.resources.ResourceKey;

// $VF: synthetic class
final class ConditionReference$$Lambda implements Function {
   private ConditionReference$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return new ConditionReference((ResourceKey<LootItemCondition>)var1);
   }
}
