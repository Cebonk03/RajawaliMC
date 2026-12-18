package net.minecraft.util.datafix.fixes;

import java.util.function.UnaryOperator;

// $VF: synthetic class
final class AttributeIdPrefixFix$$Lambda implements UnaryOperator {
   private AttributeIdPrefixFix$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return AttributeIdPrefixFix.replaceId((String)var1);
   }
}
