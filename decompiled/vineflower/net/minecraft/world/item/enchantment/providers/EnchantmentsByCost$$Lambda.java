package net.minecraft.world.item.enchantment.providers;

import java.util.function.BiFunction;
import net.minecraft.core.HolderSet;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.item.enchantment.Enchantment;

// $VF: synthetic class
final class EnchantmentsByCost$$Lambda implements BiFunction {
   private EnchantmentsByCost$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new EnchantmentsByCost((HolderSet<Enchantment>)var1, (IntProvider)var2);
   }
}
