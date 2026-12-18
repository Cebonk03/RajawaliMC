package com.destroystokyo.paper;

import com.destroystokyo.paper.event.server.ServerExceptionEvent;
import com.destroystokyo.paper.exception.ServerSchedulerException;
import com.google.common.base.Preconditions;
import org.bukkit.craftbukkit.scheduler.CraftTask;

public class ServerSchedulerReportingWrapper implements Runnable {
   private final CraftTask internalTask;

   public ServerSchedulerReportingWrapper(CraftTask internalTask) {
      this.internalTask = Preconditions.checkNotNull(internalTask, "internalTask");
   }

   @Override
   public void run() {
      try {
         this.internalTask.run();
      } catch (RuntimeException e) {
         this.internalTask.getOwner().getServer().getPluginManager().callEvent(new ServerExceptionEvent(new ServerSchedulerException(e, this.internalTask)));
         throw e;
      } catch (Throwable t) {
         this.internalTask.getOwner().getServer().getPluginManager().callEvent(new ServerExceptionEvent(new ServerSchedulerException(t, this.internalTask)));
      }
   }

   public CraftTask getInternalTask() {
      return this.internalTask;
   }
}
