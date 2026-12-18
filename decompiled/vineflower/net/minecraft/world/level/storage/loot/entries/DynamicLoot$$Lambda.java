package net.minecraft.world.level.storage.loot.entries;

import com.mojang.datafixers.util.Function5;
import java.util.List;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

// $VF: synthetic class
final class DynamicLoot$$Lambda implements Function5 {
   private DynamicLoot$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4, Object var5) {
      return new DynamicLoot((Identifier)var1, (Integer)var2, (Integer)var3, (List<LootItemCondition>)var4, (List<LootItemFunction>)var5);
   }
}
