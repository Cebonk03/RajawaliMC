package com.google.common.io;

import com.google.common.graph.SuccessorsFunction;
import java.io.File;

// $VF: synthetic class
final class Files$$Lambda implements SuccessorsFunction {
   private Files$$Lambda() {
   }

   @Override
   public Iterable successors(Object var1) {
      return Files.lambda$static$0((File)var1);
   }
}
