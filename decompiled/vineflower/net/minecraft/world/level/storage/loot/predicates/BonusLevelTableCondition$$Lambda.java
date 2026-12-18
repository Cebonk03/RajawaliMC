package net.minecraft.world.level.storage.loot.predicates;

import java.util.List;
import java.util.function.BiFunction;
import net.minecraft.core.Holder;
import net.minecraft.world.item.enchantment.Enchantment;

// $VF: synthetic class
final class BonusLevelTableCondition$$Lambda implements BiFunction {
   private BonusLevelTableCondition$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2) {
      return new BonusLevelTableCondition((Holder<Enchantment>)var1, (List<Float>)var2);
   }
}
