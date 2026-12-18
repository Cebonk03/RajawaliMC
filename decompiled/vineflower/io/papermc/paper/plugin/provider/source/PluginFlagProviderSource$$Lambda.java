package io.papermc.paper.plugin.provider.source;

import java.nio.file.Path;
import java.util.function.Function;

// $VF: synthetic class
final class PluginFlagProviderSource$$Lambda implements Function {
   private final String arg$1;

   private PluginFlagProviderSource$$Lambda(String var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object apply(Object var1) {
      return PluginFlagProviderSource.lambda$static$0(this.arg$1, (Path)var1);
   }
}
