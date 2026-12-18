package com.universeprojects.util.thread.world;

import ca.spottedleaf.moonrise.common.util.TickThread;
import net.minecraft.server.level.ServerLevel;

public final class WorldThread extends TickThread {
   public ServerLevel tickingLevel;

   public WorldThread(String name) {
      super(name);
   }

   public WorldThread(Runnable run, String name) {
      super(run, name);
   }
}
