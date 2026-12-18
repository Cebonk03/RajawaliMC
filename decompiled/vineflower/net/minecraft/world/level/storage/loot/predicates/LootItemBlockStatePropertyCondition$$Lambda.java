package net.minecraft.world.level.storage.loot.predicates;

import java.util.function.Function;

// $VF: synthetic class
final class LootItemBlockStatePropertyCondition$$Lambda implements Function {
   private final LootItemBlockStatePropertyCondition arg$1;

   private LootItemBlockStatePropertyCondition$$Lambda(LootItemBlockStatePropertyCondition var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object apply(Object var1) {
      return LootItemBlockStatePropertyCondition.lambda$validate$3(this.arg$1, (String)var1);
   }
}
