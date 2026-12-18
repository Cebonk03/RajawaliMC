// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.util;

import java.util.concurrent.ExecutionException;
import com.google.common.base.Preconditions;

public abstract class Waitable<T> implements Runnable
{
    Throwable t;
    T value;
    Status status;
    
    public Waitable() {
        this.t = null;
        this.value = null;
        this.status = Status.WAITING;
    }
    
    @Override
    public final void run() {
        synchronized (this) {
            Preconditions.checkState(this.status == Status.WAITING, "Invalid state %s", this.status);
            this.status = Status.RUNNING;
        }
        try {
            this.value = this.evaluate();
        }
        catch (final Throwable t) {
            this.t = t;
            synchronized (this) {
                this.status = Status.FINISHED;
                this.notifyAll();
            }
        }
        finally {
            synchronized (this) {
                this.status = Status.FINISHED;
                this.notifyAll();
            }
        }
    }
    
    protected abstract T evaluate();
    
    public synchronized T get() throws InterruptedException, ExecutionException {
        while (this.status != Status.FINISHED) {
            this.wait();
        }
        if (this.t != null) {
            throw new ExecutionException(this.t);
        }
        return this.value;
    }
    
    private enum Status
    {
        WAITING, 
        RUNNING, 
        FINISHED;
    }
}
