// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper.exception;

import com.google.common.base.Preconditions;
import org.bukkit.scheduler.BukkitTask;

public class ServerSchedulerException extends ServerPluginException
{
    private final BukkitTask task;
    
    public ServerSchedulerException(final String message, final Throwable cause, final BukkitTask task) {
        super(message, cause, task.getOwner());
        this.task = Preconditions.checkNotNull(task, (Object)"task");
    }
    
    public ServerSchedulerException(final Throwable cause, final BukkitTask task) {
        super(cause, task.getOwner());
        this.task = Preconditions.checkNotNull(task, (Object)"task");
    }
    
    protected ServerSchedulerException(final String message, final Throwable cause, final boolean enableSuppression, final boolean writableStackTrace, final BukkitTask task) {
        super(message, cause, enableSuppression, writableStackTrace, task.getOwner());
        this.task = Preconditions.checkNotNull(task, (Object)"task");
    }
    
    public BukkitTask getTask() {
        return this.task;
    }
}
