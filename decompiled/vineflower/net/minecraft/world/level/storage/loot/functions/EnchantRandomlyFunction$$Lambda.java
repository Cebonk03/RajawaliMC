package net.minecraft.world.level.storage.loot.functions;

import com.mojang.datafixers.util.Function3;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.HolderSet;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

// $VF: synthetic class
final class EnchantRandomlyFunction$$Lambda implements Function3 {
   private EnchantRandomlyFunction$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3) {
      return new EnchantRandomlyFunction((List<LootItemCondition>)var1, (Optional<HolderSet<Enchantment>>)var2, (Boolean)var3);
   }
}
