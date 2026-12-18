package io.papermc.paper.adventure.providers;

import java.util.function.Predicate;
import net.minecraft.resources.Identifier;

// $VF: synthetic class
final class ClickCallbackProviderImpl$DialogClickManager$$Lambda implements Predicate {
   private final Identifier arg$1;

   private ClickCallbackProviderImpl$DialogClickManager$$Lambda(Identifier var1) {
      this.arg$1 = var1;
   }

   @Override
   public boolean test(Object var1) {
      return this.arg$1.equals((Identifier)var1);
   }
}
