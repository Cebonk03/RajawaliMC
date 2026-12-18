package net.minecraft.advancements.criterion;

import com.mojang.datafixers.util.Function7;
import java.util.Optional;

// $VF: synthetic class
final class InputPredicate$$Lambda implements Function7 {
   private InputPredicate$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4, Object var5, Object var6, Object var7) {
      return new InputPredicate(
         (Optional<Boolean>)var1,
         (Optional<Boolean>)var2,
         (Optional<Boolean>)var3,
         (Optional<Boolean>)var4,
         (Optional<Boolean>)var5,
         (Optional<Boolean>)var6,
         (Optional<Boolean>)var7
      );
   }
}
