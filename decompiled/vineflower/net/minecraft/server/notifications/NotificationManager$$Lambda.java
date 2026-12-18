package net.minecraft.server.notifications;

import java.util.function.Consumer;

// $VF: synthetic class
final class NotificationManager$$Lambda implements Consumer {
   private NotificationManager$$Lambda() {
   }

   @Override
   public void accept(Object var1) {
      ((NotificationService)var1).serverShuttingDown();
   }
}
