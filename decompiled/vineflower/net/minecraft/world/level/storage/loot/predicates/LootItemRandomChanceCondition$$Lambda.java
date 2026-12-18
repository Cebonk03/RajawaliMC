package net.minecraft.world.level.storage.loot.predicates;

import java.util.function.Function;
import net.minecraft.world.level.storage.loot.providers.number.NumberProvider;

// $VF: synthetic class
final class LootItemRandomChanceCondition$$Lambda implements Function {
   private LootItemRandomChanceCondition$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return new LootItemRandomChanceCondition((NumberProvider)var1);
   }
}
