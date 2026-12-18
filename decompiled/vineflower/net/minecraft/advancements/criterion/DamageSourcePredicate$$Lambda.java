package net.minecraft.advancements.criterion;

import com.mojang.datafixers.util.Function4;
import java.util.List;
import java.util.Optional;
import net.minecraft.world.damagesource.DamageType;

// $VF: synthetic class
final class DamageSourcePredicate$$Lambda implements Function4 {
   private DamageSourcePredicate$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4) {
      return new DamageSourcePredicate(
         (List<TagPredicate<DamageType>>)var1, (Optional<EntityPredicate>)var2, (Optional<EntityPredicate>)var3, (Optional<Boolean>)var4
      );
   }
}
