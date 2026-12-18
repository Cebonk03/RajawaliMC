package net.minecraft.world.item.enchantment.providers;

import java.util.function.BiFunction;
import net.minecraft.core.Holder;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.item.enchantment.Enchantment;

// $VF: synthetic class
final class SingleEnchantment$$Lambda implements BiFunction {
   private SingleEnchantment$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new SingleEnchantment((Holder<Enchantment>)var1, (IntProvider)var2);
   }
}
