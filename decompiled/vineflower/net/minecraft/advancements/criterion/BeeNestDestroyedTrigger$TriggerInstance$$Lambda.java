package net.minecraft.advancements.criterion;

import com.mojang.datafixers.util.Function4;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.world.level.block.Block;

// $VF: synthetic class
final class BeeNestDestroyedTrigger$TriggerInstance$$Lambda implements Function4 {
   private BeeNestDestroyedTrigger$TriggerInstance$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4) {
      return new BeeNestDestroyedTrigger.TriggerInstance(
         (Optional<ContextAwarePredicate>)var1, (Optional<Holder<Block>>)var2, (Optional<ItemPredicate>)var3, (MinMaxBounds.Ints)var4
      );
   }
}
