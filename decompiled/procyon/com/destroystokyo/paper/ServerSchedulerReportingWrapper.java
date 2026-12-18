// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper;

import org.bukkit.event.Event;
import com.destroystokyo.paper.exception.ServerException;
import com.destroystokyo.paper.event.server.ServerExceptionEvent;
import org.bukkit.scheduler.BukkitTask;
import com.destroystokyo.paper.exception.ServerSchedulerException;
import com.google.common.base.Preconditions;
import org.bukkit.craftbukkit.scheduler.CraftTask;

public class ServerSchedulerReportingWrapper implements Runnable
{
    private final CraftTask internalTask;
    
    public ServerSchedulerReportingWrapper(final CraftTask internalTask) {
        this.internalTask = Preconditions.checkNotNull(internalTask, (Object)"internalTask");
    }
    
    @Override
    public void run() {
        try {
            this.internalTask.run();
        }
        catch (final RuntimeException e) {
            this.internalTask.getOwner().getServer().getPluginManager().callEvent(new ServerExceptionEvent(new ServerSchedulerException(e, this.internalTask)));
            throw e;
        }
        catch (final Throwable t) {
            this.internalTask.getOwner().getServer().getPluginManager().callEvent(new ServerExceptionEvent(new ServerSchedulerException(t, this.internalTask)));
        }
    }
    
    public CraftTask getInternalTask() {
        return this.internalTask;
    }
}
