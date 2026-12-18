// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.thread;

import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.Executor;

public class ConsecutiveExecutor extends AbstractConsecutiveExecutor<Runnable>
{
    public ConsecutiveExecutor(final Executor executor, final String name) {
        super(new StrictQueue.QueueStrictQueue(new ConcurrentLinkedQueue<Runnable>()), executor, name);
    }
    
    @Override
    public Runnable wrapRunnable(final Runnable runnable) {
        return runnable;
    }
}
