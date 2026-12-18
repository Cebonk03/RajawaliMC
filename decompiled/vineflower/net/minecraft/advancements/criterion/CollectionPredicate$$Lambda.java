package net.minecraft.advancements.criterion;

import com.mojang.datafixers.util.Function3;
import java.util.Optional;

// $VF: synthetic class
final class CollectionPredicate$$Lambda implements Function3 {
   private CollectionPredicate$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3) {
      return new CollectionPredicate((Optional)var1, (Optional)var2, (Optional<MinMaxBounds.Ints>)var3);
   }
}
