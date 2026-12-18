package org.jline.reader.impl.history;

import java.nio.file.Path;
import java.util.function.Consumer;

// $VF: synthetic class
final class DefaultHistory$$Lambda implements Consumer {
   private final DefaultHistory arg$1;
   private final Path arg$2;

   private DefaultHistory$$Lambda(DefaultHistory var1, Path var2) {
      this.arg$1 = var1;
      this.arg$2 = var2;
   }

   @Override
   public void accept(Object var1) {
      this.arg$1.lambda$load$0(this.arg$2, (String)var1);
   }
}
