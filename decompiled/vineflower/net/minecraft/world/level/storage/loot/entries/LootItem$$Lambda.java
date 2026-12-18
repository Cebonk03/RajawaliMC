package net.minecraft.world.level.storage.loot.entries;

import com.mojang.datafixers.util.Function5;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

// $VF: synthetic class
final class LootItem$$Lambda implements Function5 {
   private LootItem$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4, Object var5) {
      return new LootItem((Holder<Item>)var1, (Integer)var2, (Integer)var3, (List<LootItemCondition>)var4, (List<LootItemFunction>)var5);
   }
}
