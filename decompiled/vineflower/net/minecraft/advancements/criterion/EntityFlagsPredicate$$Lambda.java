package net.minecraft.advancements.criterion;

import com.mojang.datafixers.util.Function9;
import java.util.Optional;

// $VF: synthetic class
final class EntityFlagsPredicate$$Lambda implements Function9 {
   private EntityFlagsPredicate$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4, Object var5, Object var6, Object var7, Object var8, Object var9) {
      return new EntityFlagsPredicate(
         (Optional<Boolean>)var1,
         (Optional<Boolean>)var2,
         (Optional<Boolean>)var3,
         (Optional<Boolean>)var4,
         (Optional<Boolean>)var5,
         (Optional<Boolean>)var6,
         (Optional<Boolean>)var7,
         (Optional<Boolean>)var8,
         (Optional<Boolean>)var9
      );
   }
}
