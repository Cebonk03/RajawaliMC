package io.papermc.paper;

import java.util.function.Consumer;
import org.slf4j.Logger;

// $VF: synthetic class
final class PaperBootstrap$$Lambda implements Consumer {
   private final Logger arg$1;

   private PaperBootstrap$$Lambda(Logger var1) {
      this.arg$1 = var1;
   }

   @Override
   public void accept(Object var1) {
      this.arg$1.info((String)var1);
   }
}
