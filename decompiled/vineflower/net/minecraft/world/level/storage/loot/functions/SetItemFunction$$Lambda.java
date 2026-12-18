package net.minecraft.world.level.storage.loot.functions;

import java.util.List;
import java.util.function.BiFunction;
import net.minecraft.core.Holder;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

// $VF: synthetic class
final class SetItemFunction$$Lambda implements BiFunction {
   private SetItemFunction$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new SetItemFunction((List<LootItemCondition>)var1, (Holder<Item>)var2);
   }
}
