package io.papermc.asm.rules.method;

import io.papermc.asm.rules.RewriteRule;
import org.objectweb.asm.commons.GeneratorAdapter;

// $VF: synthetic class
final class MethodRewriteRule$1$$Lambda implements RewriteRule.GeneratorAdapterFactory {
   private final <unrepresentable> arg$1;

   private MethodRewriteRule$1$$Lambda(<unrepresentable> var1) {
      this.arg$1 = var1;
   }

   @Override
   public GeneratorAdapter create(int var1, String var2, String var3) {
      return this.arg$1.lambda$visitEnd$0(var1, var2, var3);
   }
}
