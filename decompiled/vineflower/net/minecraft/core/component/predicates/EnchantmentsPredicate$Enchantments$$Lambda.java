package net.minecraft.core.component.predicates;

import java.util.List;
import java.util.function.Function;
import net.minecraft.advancements.criterion.EnchantmentPredicate;

// $VF: synthetic class
final class EnchantmentsPredicate$Enchantments$$Lambda implements Function {
   private EnchantmentsPredicate$Enchantments$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return new EnchantmentsPredicate.Enchantments((List<EnchantmentPredicate>)var1);
   }
}
