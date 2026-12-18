package net.minecraft.world.level.storage.loot.functions;

import com.mojang.datafixers.util.Function4;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.providers.number.NumberProvider;

// $VF: synthetic class
final class EnchantedCountIncreaseFunction$$Lambda implements Function4 {
   private EnchantedCountIncreaseFunction$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4) {
      return new EnchantedCountIncreaseFunction((List<LootItemCondition>)var1, (Holder<Enchantment>)var2, (NumberProvider)var3, (Integer)var4);
   }
}
