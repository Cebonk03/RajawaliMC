package net.minecraft.world.item.enchantment.providers;

import com.mojang.datafixers.util.Function3;
import net.minecraft.core.HolderSet;
import net.minecraft.world.item.enchantment.Enchantment;

// $VF: synthetic class
final class EnchantmentsByCostWithDifficulty$$Lambda implements Function3 {
   private EnchantmentsByCostWithDifficulty$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3) {
      return new EnchantmentsByCostWithDifficulty((HolderSet<Enchantment>)var1, (Integer)var2, (Integer)var3);
   }
}
