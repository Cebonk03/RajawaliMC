package net.minecraft.world.level.storage.loot.functions;

import com.mojang.datafixers.util.Function4;
import java.util.List;
import java.util.Optional;
import net.minecraft.advancements.criterion.ItemPredicate;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

// $VF: synthetic class
final class FilteredFunction$$Lambda implements Function4 {
   private FilteredFunction$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4) {
      return new FilteredFunction((List<LootItemCondition>)var1, (ItemPredicate)var2, (Optional<LootItemFunction>)var3, (Optional<LootItemFunction>)var4);
   }
}
