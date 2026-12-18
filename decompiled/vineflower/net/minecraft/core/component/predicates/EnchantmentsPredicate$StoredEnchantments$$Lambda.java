package net.minecraft.core.component.predicates;

import java.util.List;
import java.util.function.Function;
import net.minecraft.advancements.criterion.EnchantmentPredicate;

// $VF: synthetic class
final class EnchantmentsPredicate$StoredEnchantments$$Lambda implements Function {
   private EnchantmentsPredicate$StoredEnchantments$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return new EnchantmentsPredicate.StoredEnchantments((List<EnchantmentPredicate>)var1);
   }
}
