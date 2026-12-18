package io.papermc.paper.pluginremap;

import java.io.PrintWriter;
import java.util.function.Consumer;

// $VF: synthetic class
final class DebugLogger$$Lambda implements Consumer {
   private DebugLogger$$Lambda() {
   }

   @Override
   public void accept(Object var1) {
      ((PrintWriter)var1).close();
   }
}
