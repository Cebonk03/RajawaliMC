// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.threadedregions.scheduler;

import org.jetbrains.annotations.NotNull;
import org.bukkit.plugin.Plugin;

public interface ScheduledTask
{
    @NotNull
    Plugin getOwningPlugin();
    
    boolean isRepeatingTask();
    
    @NotNull
    CancelledState cancel();
    
    @NotNull
    ExecutionState getExecutionState();
    
    default boolean isCancelled() {
        final ExecutionState state = this.getExecutionState();
        return state == ExecutionState.CANCELLED || state == ExecutionState.CANCELLED_RUNNING;
    }
    
    public enum CancelledState
    {
        CANCELLED_BY_CALLER, 
        CANCELLED_ALREADY, 
        RUNNING, 
        ALREADY_EXECUTED, 
        NEXT_RUNS_CANCELLED, 
        NEXT_RUNS_CANCELLED_ALREADY;
    }
    
    public enum ExecutionState
    {
        IDLE, 
        RUNNING, 
        FINISHED, 
        CANCELLED, 
        CANCELLED_RUNNING;
    }
}
