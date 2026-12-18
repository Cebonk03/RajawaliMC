package net.minecraft.server.network;

import java.util.concurrent.ThreadFactory;

// $VF: synthetic class
final class ServerTextFilter$$Lambda implements ThreadFactory {
   private ServerTextFilter$$Lambda() {
   }

   @Override
   public Thread newThread(Runnable var1) {
      return ServerTextFilter.lambda$static$0(var1);
   }
}
