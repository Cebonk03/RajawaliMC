package org.spigotmc;

import ca.spottedleaf.moonrise.common.util.TickThread;
import com.universeprojects.config.UniverseConfig;
import net.minecraft.server.MinecraftServer;

public class AsyncCatcher {
   public static void catchOp(String reason) {
      if (!UniverseConfig.allowAsynchronousEventCalls && !TickThread.isTickThread()) {
         MinecraftServer.LOGGER.error("Thread {} failed main thread check: {}", Thread.currentThread().getName(), reason, new Throwable());
         throw new IllegalStateException("Asynchronous " + reason + "!");
      }
   }
}
