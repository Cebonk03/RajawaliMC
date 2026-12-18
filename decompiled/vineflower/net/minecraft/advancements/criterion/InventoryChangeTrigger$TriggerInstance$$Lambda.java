package net.minecraft.advancements.criterion;

import com.mojang.datafixers.util.Function3;
import java.util.List;
import java.util.Optional;

// $VF: synthetic class
final class InventoryChangeTrigger$TriggerInstance$$Lambda implements Function3 {
   private InventoryChangeTrigger$TriggerInstance$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3) {
      return new InventoryChangeTrigger.TriggerInstance(
         (Optional<ContextAwarePredicate>)var1, (InventoryChangeTrigger.TriggerInstance.Slots)var2, (List<ItemPredicate>)var3
      );
   }
}
