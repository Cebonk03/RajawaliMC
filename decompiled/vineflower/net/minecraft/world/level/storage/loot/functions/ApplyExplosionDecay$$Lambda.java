package net.minecraft.world.level.storage.loot.functions;

import java.util.List;
import java.util.function.Function;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

// $VF: synthetic class
final class ApplyExplosionDecay$$Lambda implements Function {
   private ApplyExplosionDecay$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return new ApplyExplosionDecay((List<LootItemCondition>)var1);
   }
}
