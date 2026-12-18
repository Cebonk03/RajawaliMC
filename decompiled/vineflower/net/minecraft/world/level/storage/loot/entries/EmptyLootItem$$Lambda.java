package net.minecraft.world.level.storage.loot.entries;

import com.mojang.datafixers.util.Function4;
import java.util.List;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

// $VF: synthetic class
final class EmptyLootItem$$Lambda implements Function4 {
   private EmptyLootItem$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4) {
      return new EmptyLootItem((Integer)var1, (Integer)var2, (List<LootItemCondition>)var3, (List<LootItemFunction>)var4);
   }
}
