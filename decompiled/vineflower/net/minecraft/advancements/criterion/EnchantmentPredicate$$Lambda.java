package net.minecraft.advancements.criterion;

import java.util.Optional;
import java.util.function.BiFunction;
import net.minecraft.core.HolderSet;
import net.minecraft.world.item.enchantment.Enchantment;

// $VF: synthetic class
final class EnchantmentPredicate$$Lambda implements BiFunction {
   private EnchantmentPredicate$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new EnchantmentPredicate((Optional<HolderSet<Enchantment>>)var1, (MinMaxBounds.Ints)var2);
   }
}
