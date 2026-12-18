package net.minecraft.advancements.criterion;

import com.mojang.datafixers.util.Function3;
import java.util.Optional;

// $VF: synthetic class
final class EntityPredicate$LocationWrapper$$Lambda implements Function3 {
   private EntityPredicate$LocationWrapper$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3) {
      return new EntityPredicate.LocationWrapper((Optional<LocationPredicate>)var1, (Optional<LocationPredicate>)var2, (Optional<LocationPredicate>)var3);
   }
}
