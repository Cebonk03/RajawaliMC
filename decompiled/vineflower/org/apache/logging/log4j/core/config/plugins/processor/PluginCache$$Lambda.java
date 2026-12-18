package org.apache.logging.log4j.core.config.plugins.processor;

import java.util.function.Function;

// $VF: synthetic class
final class PluginCache$$Lambda implements Function {
   private final String arg$1;
   private final String arg$2;
   private final boolean arg$3;
   private final boolean arg$4;
   private final String arg$5;

   private PluginCache$$Lambda(String var1, String var2, boolean var3, boolean var4, String var5) {
      this.arg$1 = var1;
      this.arg$2 = var2;
      this.arg$3 = var3;
      this.arg$4 = var4;
      this.arg$5 = var5;
   }

   @Override
   public Object apply(Object var1) {
      return PluginCache.lambda$loadCacheFiles$1(this.arg$1, this.arg$2, this.arg$3, this.arg$4, this.arg$5, (String)var1);
   }
}
