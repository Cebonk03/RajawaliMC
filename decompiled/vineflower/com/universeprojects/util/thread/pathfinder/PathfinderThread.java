package com.universeprojects.util.thread.pathfinder;

import ca.spottedleaf.moonrise.common.util.TickThread;

public class PathfinderThread extends TickThread {
   public PathfinderThread(Runnable task, String threadName) {
      super(task, threadName);
   }
}
