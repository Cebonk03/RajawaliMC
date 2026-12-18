package net.minecraft.world.level.storage.loot.functions;

import com.mojang.datafixers.util.Function3;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.HolderSet;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.providers.number.NumberProvider;

// $VF: synthetic class
final class EnchantWithLevelsFunction$$Lambda implements Function3 {
   private EnchantWithLevelsFunction$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3) {
      return new EnchantWithLevelsFunction((List<LootItemCondition>)var1, (NumberProvider)var2, (Optional<HolderSet<Enchantment>>)var3);
   }
}
