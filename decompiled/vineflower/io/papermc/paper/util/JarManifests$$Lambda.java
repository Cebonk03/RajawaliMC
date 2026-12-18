package io.papermc.paper.util;

import java.util.function.Function;

// $VF: synthetic class
final class JarManifests$$Lambda implements Function {
   private final Class arg$1;

   private JarManifests$$Lambda(Class var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object apply(Object var1) {
      return JarManifests.lambda$manifest$0(this.arg$1, (ClassLoader)var1);
   }
}
