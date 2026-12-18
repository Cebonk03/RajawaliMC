package org.apache.logging.log4j.status;

import java.util.function.Consumer;

// $VF: synthetic class
final class StatusLogger$$Lambda implements Consumer {
   private final StatusLogger arg$1;
   private final StatusData arg$2;

   private StatusLogger$$Lambda(StatusLogger var1, StatusData var2) {
      this.arg$1 = var1;
      this.arg$2 = var2;
   }

   @Override
   public void accept(Object var1) {
      this.arg$1.lambda$notifyListeners$0(this.arg$2, (StatusListener)var1);
   }
}
