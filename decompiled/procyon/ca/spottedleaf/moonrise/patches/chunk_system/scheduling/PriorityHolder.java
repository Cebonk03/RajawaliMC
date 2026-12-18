// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.moonrise.patches.chunk_system.scheduling;

import ca.spottedleaf.concurrentutil.util.ConcurrentUtil;
import ca.spottedleaf.concurrentutil.util.Priority;
import java.lang.invoke.VarHandle;

public abstract class PriorityHolder
{
    protected volatile int priority;
    protected static final VarHandle PRIORITY_HANDLE;
    protected static final int PRIORITY_SCHEDULED = Integer.MIN_VALUE;
    protected static final int PRIORITY_EXECUTED = 1073741824;
    
    protected final int getPriorityVolatile() {
        return PriorityHolder.PRIORITY_HANDLE.getVolatile(this);
    }
    
    protected final int compareAndExchangePriorityVolatile(final int expect, final int update) {
        return PriorityHolder.PRIORITY_HANDLE.compareAndExchange(this, expect, update);
    }
    
    protected final int getAndOrPriorityVolatile(final int val) {
        return PriorityHolder.PRIORITY_HANDLE.getAndBitwiseOr(this, val);
    }
    
    protected final void setPriorityPlain(final int val) {
        PriorityHolder.PRIORITY_HANDLE.set(this, val);
    }
    
    protected PriorityHolder(final Priority priority) {
        if (!Priority.isValidPriority(priority)) {
            throw new IllegalArgumentException("Invalid priority " + String.valueOf(priority));
        }
        this.setPriorityPlain(priority.priority);
    }
    
    public boolean isScheduled() {
        return (this.getPriorityVolatile() & Integer.MIN_VALUE) != 0x0;
    }
    
    public boolean markExecuting() {
        return (this.getAndOrPriorityVolatile(1073741824) & 0x40000000) == 0x0;
    }
    
    public boolean isMarkedExecuted() {
        return (this.getPriorityVolatile() & 0x40000000) != 0x0;
    }
    
    public void cancel() {
        if ((this.getAndOrPriorityVolatile(1073741824) & 0x40000000) != 0x0) {
            return;
        }
        this.cancelScheduled();
    }
    
    public void schedule() {
        int priority = this.getPriorityVolatile();
        if ((priority & Integer.MIN_VALUE) != 0x0) {
            throw new IllegalStateException("schedule() called twice");
        }
        if ((priority & 0x40000000) != 0x0) {
            return;
        }
        this.scheduleTask(Priority.getPriority(priority));
        int failures = 0;
        while (priority != (priority = this.compareAndExchangePriorityVolatile(priority, priority | Integer.MIN_VALUE))) {
            if ((priority & Integer.MIN_VALUE) != 0x0) {
                throw new IllegalStateException("schedule() called twice");
            }
            if ((priority & 0x40000000) != 0x0) {
                return;
            }
            this.setPriorityScheduled(Priority.getPriority(priority));
            ++failures;
            for (int i = 0; i < failures; ++i) {
                ConcurrentUtil.backoff();
            }
        }
    }
    
    public final Priority getPriority() {
        final int ret = this.getPriorityVolatile();
        if ((ret & 0x40000000) != 0x0) {
            return Priority.COMPLETING;
        }
        if ((ret & Integer.MIN_VALUE) != 0x0) {
            return this.getScheduledPriority();
        }
        return Priority.getPriority(ret);
    }
    
    public final void lowerPriority(final Priority priority) {
        if (!Priority.isValidPriority(priority)) {
            throw new IllegalArgumentException("Invalid priority " + String.valueOf(priority));
        }
        int failures = 0;
        int curr = this.getPriorityVolatile();
        while ((curr & 0x40000000) == 0x0) {
            if ((curr & Integer.MIN_VALUE) != 0x0) {
                this.lowerPriorityScheduled(priority);
                return;
            }
            if (!priority.isLowerPriority(curr)) {
                return;
            }
            if (curr == (curr = this.compareAndExchangePriorityVolatile(curr, priority.priority))) {
                return;
            }
            ++failures;
            for (int i = 0; i < failures; ++i) {
                ConcurrentUtil.backoff();
            }
        }
    }
    
    public final void setPriority(final Priority priority) {
        if (!Priority.isValidPriority(priority)) {
            throw new IllegalArgumentException("Invalid priority " + String.valueOf(priority));
        }
        int failures = 0;
        int curr = this.getPriorityVolatile();
        while ((curr & 0x40000000) == 0x0) {
            if ((curr & Integer.MIN_VALUE) != 0x0) {
                this.setPriorityScheduled(priority);
                return;
            }
            if (curr == (curr = this.compareAndExchangePriorityVolatile(curr, priority.priority))) {
                return;
            }
            ++failures;
            for (int i = 0; i < failures; ++i) {
                ConcurrentUtil.backoff();
            }
        }
    }
    
    public final void raisePriority(final Priority priority) {
        if (!Priority.isValidPriority(priority)) {
            throw new IllegalArgumentException("Invalid priority " + String.valueOf(priority));
        }
        int failures = 0;
        int curr = this.getPriorityVolatile();
        while ((curr & 0x40000000) == 0x0) {
            if ((curr & Integer.MIN_VALUE) != 0x0) {
                this.raisePriorityScheduled(priority);
                return;
            }
            if (!priority.isHigherPriority(curr)) {
                return;
            }
            if (curr == (curr = this.compareAndExchangePriorityVolatile(curr, priority.priority))) {
                return;
            }
            ++failures;
            for (int i = 0; i < failures; ++i) {
                ConcurrentUtil.backoff();
            }
        }
    }
    
    protected abstract void cancelScheduled();
    
    protected abstract Priority getScheduledPriority();
    
    protected abstract void scheduleTask(final Priority p0);
    
    protected abstract void lowerPriorityScheduled(final Priority p0);
    
    protected abstract void setPriorityScheduled(final Priority p0);
    
    protected abstract void raisePriorityScheduled(final Priority p0);
    
    static {
        PRIORITY_HANDLE = ConcurrentUtil.getVarHandle(PriorityHolder.class, "priority", Integer.TYPE);
    }
}
