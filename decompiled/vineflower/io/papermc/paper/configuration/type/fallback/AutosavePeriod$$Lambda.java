package io.papermc.paper.configuration.type.fallback;

import java.util.function.Supplier;
import net.minecraft.server.MinecraftServer;

// $VF: synthetic class
final class AutosavePeriod$$Lambda implements Supplier {
   private AutosavePeriod$$Lambda() {
   }

   @Override
   public Object get() {
      return MinecraftServer.getServer();
   }
}
