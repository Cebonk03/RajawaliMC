// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.thread;

import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import java.util.concurrent.Executor;

public class PriorityConsecutiveExecutor extends AbstractConsecutiveExecutor<StrictQueue.RunnableWithPriority>
{
    public PriorityConsecutiveExecutor(final int size, final Executor executor, final String name) {
        super(new StrictQueue.FixedPriorityQueue(size), executor, name);
    }
    
    @Override
    public StrictQueue.RunnableWithPriority wrapRunnable(final Runnable runnable) {
        return new StrictQueue.RunnableWithPriority(0, runnable);
    }
    
    public <Source> CompletableFuture<Source> scheduleWithResult(final int priority, final Consumer<CompletableFuture<Source>> resultConsumer) {
        final CompletableFuture<Source> completableFuture = new CompletableFuture<Source>();
        this.schedule(new StrictQueue.RunnableWithPriority(priority, () -> resultConsumer.accept(completableFuture)));
        return completableFuture;
    }
}
