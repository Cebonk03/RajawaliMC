package io.papermc.paper.util.sanitizer;

import java.util.function.UnaryOperator;
import net.minecraft.world.item.component.ItemContainerContents;

// $VF: synthetic class
final class OversizedItemComponentSanitizer$$Lambda implements UnaryOperator {
   private OversizedItemComponentSanitizer$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return OversizedItemComponentSanitizer.sanitizeItemContainerContents((ItemContainerContents)var1);
   }
}
