package io.papermc.paper.util.sanitizer;

import java.util.function.UnaryOperator;
import net.minecraft.world.item.alchemy.PotionContents;

// $VF: synthetic class
final class ItemComponentSanitizer$$Lambda implements UnaryOperator {
   private ItemComponentSanitizer$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return ItemComponentSanitizer.sanitizePotionContents((PotionContents)var1);
   }
}
