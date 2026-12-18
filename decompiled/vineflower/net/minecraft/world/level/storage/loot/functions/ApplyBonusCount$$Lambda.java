package net.minecraft.world.level.storage.loot.functions;

import com.mojang.datafixers.util.Function3;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

// $VF: synthetic class
final class ApplyBonusCount$$Lambda implements Function3 {
   private ApplyBonusCount$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3) {
      return new ApplyBonusCount((List<LootItemCondition>)var1, (Holder<Enchantment>)var2, (ApplyBonusCount.Formula)var3);
   }
}
