package io.papermc.paper.pluginremap.reflect;

import io.papermc.asm.rules.RewriteRule;
import java.util.function.Consumer;

// $VF: synthetic class
final class ReflectionRemapper$$Lambda implements Consumer {
   private ReflectionRemapper$$Lambda() {
   }

   @Override
   public void accept(Object var1) {
      ReflectionRemapper.lambda$static$0((RewriteRule.ChainBuilder)var1);
   }
}
