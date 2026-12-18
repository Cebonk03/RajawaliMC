package net.minecraft.world.entity.npc.villager;

import java.util.function.UnaryOperator;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentExactPredicate;

// $VF: synthetic class
final class VillagerTrades$$Lambda implements UnaryOperator {
   private final Holder arg$1;

   private VillagerTrades$$Lambda(Holder var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object apply(Object var1) {
      return VillagerTrades.lambda$potionCost$1(this.arg$1, (DataComponentExactPredicate.Builder)var1);
   }
}
