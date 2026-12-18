package net.minecraft.advancements.criterion;

import com.mojang.datafixers.util.Function16;
import java.util.Optional;

// $VF: synthetic class
final class EntityPredicate$$Lambda implements Function16 {
   private EntityPredicate$$Lambda() {
   }

   @Override
   public Object apply(
      Object var1,
      Object var2,
      Object var3,
      Object var4,
      Object var5,
      Object var6,
      Object var7,
      Object var8,
      Object var9,
      Object var10,
      Object var11,
      Object var12,
      Object var13,
      Object var14,
      Object var15,
      Object var16
   ) {
      return new EntityPredicate(
         (Optional<EntityTypePredicate>)var1,
         (Optional<DistancePredicate>)var2,
         (Optional<MovementPredicate>)var3,
         (EntityPredicate.LocationWrapper)var4,
         (Optional<MobEffectsPredicate>)var5,
         (Optional<NbtPredicate>)var6,
         (Optional<EntityFlagsPredicate>)var7,
         (Optional<EntityEquipmentPredicate>)var8,
         (Optional<EntitySubPredicate>)var9,
         (Optional<Integer>)var10,
         (Optional<EntityPredicate>)var11,
         (Optional<EntityPredicate>)var12,
         (Optional<EntityPredicate>)var13,
         (Optional<String>)var14,
         (Optional<SlotsPredicate>)var15,
         (DataComponentMatchers)var16
      );
   }
}
