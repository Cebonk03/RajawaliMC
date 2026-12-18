package io.papermc.paper.pluginremap;

import java.nio.file.Path;
import java.util.function.Function;

// $VF: synthetic class
final class PluginRemapper$$Lambda implements Function {
   private final PluginRemapper arg$1;
   private final boolean arg$2;
   private final Path arg$3;
   private final Path arg$4;

   private PluginRemapper$$Lambda(PluginRemapper var1, boolean var2, Path var3, Path var4) {
      this.arg$1 = var1;
      this.arg$2 = var2;
      this.arg$3 = var3;
      this.arg$4 = var4;
   }

   @Override
   public Object apply(Object var1) {
      return this.arg$1.lambda$remap$7(this.arg$2, this.arg$3, this.arg$4, (Path)var1);
   }
}
