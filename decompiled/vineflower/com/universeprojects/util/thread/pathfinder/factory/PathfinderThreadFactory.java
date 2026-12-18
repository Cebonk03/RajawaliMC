package com.universeprojects.util.thread.pathfinder.factory;

import com.universeprojects.util.thread.pathfinder.PathfinderThread;
import java.util.concurrent.ThreadFactory;
import org.jetbrains.annotations.NotNull;

public class PathfinderThreadFactory implements ThreadFactory {
   private int threadCount = 1;

   @Override
   public Thread newThread(@NotNull Runnable runnable) {
      return new PathfinderThread(runnable, "universe-path-processor-" + this.threadCount++);
   }
}
