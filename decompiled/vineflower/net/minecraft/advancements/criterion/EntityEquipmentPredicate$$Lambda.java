package net.minecraft.advancements.criterion;

import com.mojang.datafixers.util.Function7;
import java.util.Optional;

// $VF: synthetic class
final class EntityEquipmentPredicate$$Lambda implements Function7 {
   private EntityEquipmentPredicate$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4, Object var5, Object var6, Object var7) {
      return new EntityEquipmentPredicate(
         (Optional<ItemPredicate>)var1,
         (Optional<ItemPredicate>)var2,
         (Optional<ItemPredicate>)var3,
         (Optional<ItemPredicate>)var4,
         (Optional<ItemPredicate>)var5,
         (Optional<ItemPredicate>)var6,
         (Optional<ItemPredicate>)var7
      );
   }
}
