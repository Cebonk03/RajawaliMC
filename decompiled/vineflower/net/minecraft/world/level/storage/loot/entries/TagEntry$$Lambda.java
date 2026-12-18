package net.minecraft.world.level.storage.loot.entries;

import com.mojang.datafixers.util.Function6;
import java.util.List;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

// $VF: synthetic class
final class TagEntry$$Lambda implements Function6 {
   private TagEntry$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4, Object var5, Object var6) {
      return new TagEntry((TagKey<Item>)var1, (Boolean)var2, (Integer)var3, (Integer)var4, (List<LootItemCondition>)var5, (List<LootItemFunction>)var6);
   }
}
