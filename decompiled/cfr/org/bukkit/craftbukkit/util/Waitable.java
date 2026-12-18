/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.util;

import com.google.common.base.Preconditions;
import java.util.concurrent.ExecutionException;

public abstract class Waitable<T>
implements Runnable {
    Throwable t = null;
    T value = null;
    Status status = Status.WAITING;

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    public final void run() {
        Waitable waitable = this;
        synchronized (waitable) {
            Preconditions.checkState(this.status == Status.WAITING, "Invalid state %s", (Object)this.status);
            this.status = Status.RUNNING;
        }
        try {
            this.value = this.evaluate();
        }
        catch (Throwable t) {
            this.t = t;
        }
        finally {
            waitable = this;
            synchronized (waitable) {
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

    private static enum Status {
        WAITING,
        RUNNING,
        FINISHED;

    }
}

