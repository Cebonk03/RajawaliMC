package io.papermc.asm.rules;

import io.papermc.asm.util.DescriptorUtils;
import java.lang.constant.ClassDesc;
import java.util.function.Function;

// $VF: synthetic class
final class OwnableRewriteRule$$Lambda implements Function {
   private OwnableRewriteRule$$Lambda() {
   }

   @Override
   public Object apply(Object var1) {
      return DescriptorUtils.toOwner((ClassDesc)var1);
   }
}
