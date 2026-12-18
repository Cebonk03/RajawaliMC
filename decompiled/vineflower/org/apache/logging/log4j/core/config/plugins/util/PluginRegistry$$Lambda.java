package org.apache.logging.log4j.core.config.plugins.util;

import org.apache.logging.log4j.util.Supplier;

// $VF: synthetic class
final class PluginRegistry$$Lambda implements Supplier {
   private final long arg$1;
   private final int arg$2;
   private final ClassLoader arg$3;

   private PluginRegistry$$Lambda(long var1, int var3, ClassLoader var4) {
      this.arg$1 = var1;
      this.arg$2 = var3;
      this.arg$3 = var4;
   }

   @Override
   public Object get() {
      return PluginRegistry.lambda$decodeCacheFiles$0(this.arg$1, this.arg$2, this.arg$3);
   }
}
