// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.concurrentutil.executor;

import ca.spottedleaf.concurrentutil.util.Priority;

public interface PrioritisedExecutor
{
    long getTotalTasksScheduled();
    
    long getTotalTasksExecuted();
    
    long generateNextSubOrder();
    
    boolean executeTask() throws IllegalStateException;
    
    boolean shutdown();
    
    boolean isShutdown();
    
    PrioritisedTask queueTask(final Runnable task);
    
    PrioritisedTask queueTask(final Runnable task, final Priority priority);
    
    PrioritisedTask queueTask(final Runnable task, final Priority priority, final long subOrder, final long stream);
    
    PrioritisedTask createTask(final Runnable task);
    
    PrioritisedTask createTask(final Runnable task, final Priority priority);
    
    PrioritisedTask createTask(final Runnable task, final Priority priority, final long subOrder, final long stream);
    
    public interface PrioritisedTask extends Cancellable
    {
        PrioritisedExecutor getExecutor();
        
        boolean queue();
        
        boolean isQueued();
        
        boolean cancel();
        
        boolean execute();
        
        Priority getPriority();
        
        boolean setPriority(final Priority priority);
        
        boolean raisePriority(final Priority priority);
        
        boolean lowerPriority(final Priority priority);
        
        long getSubOrder();
        
        boolean setSubOrder(final long subOrder);
        
        boolean raiseSubOrder(final long subOrder);
        
        boolean lowerSubOrder(final long subOrder);
        
        long getStream();
        
        boolean setStream(final long stream);
        
        boolean setPrioritySubOrderStream(final Priority priority, final long subOrder, final long stream);
        
        PrioritisedExecutor.PriorityState getPriorityState();
    }
}
