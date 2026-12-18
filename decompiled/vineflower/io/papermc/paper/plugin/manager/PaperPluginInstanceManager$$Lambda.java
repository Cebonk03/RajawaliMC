package io.papermc.paper.plugin.manager;

import java.nio.file.Path;
import java.util.function.Function;

// $VF: synthetic class
final class PaperPluginInstanceManager$$Lambda implements Function {
   private final String arg$1;

   private PaperPluginInstanceManager$$Lambda(String var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object apply(Object var1) {
      return PaperPluginInstanceManager.lambda$static$0(this.arg$1, (Path)var1);
   }
}
