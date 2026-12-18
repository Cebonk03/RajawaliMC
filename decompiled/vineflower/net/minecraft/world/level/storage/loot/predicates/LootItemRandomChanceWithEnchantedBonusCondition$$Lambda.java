package net.minecraft.world.level.storage.loot.predicates;

import com.mojang.datafixers.util.Function3;
import net.minecraft.core.Holder;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.LevelBasedValue;

// $VF: synthetic class
final class LootItemRandomChanceWithEnchantedBonusCondition$$Lambda implements Function3 {
   private LootItemRandomChanceWithEnchantedBonusCondition$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3) {
      return new LootItemRandomChanceWithEnchantedBonusCondition((Float)var1, (LevelBasedValue)var2, (Holder<Enchantment>)var3);
   }
}
