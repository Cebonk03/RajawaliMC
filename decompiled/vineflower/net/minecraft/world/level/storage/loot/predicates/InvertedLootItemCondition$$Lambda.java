package net.minecraft.world.level.storage.loot.predicates;

import java.util.function.Function;

// $VF: synthetic class
final class InvertedLootItemCondition$$Lambda implements Function {
   private InvertedLootItemCondition$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return new InvertedLootItemCondition((LootItemCondition)var1);
   }
}
