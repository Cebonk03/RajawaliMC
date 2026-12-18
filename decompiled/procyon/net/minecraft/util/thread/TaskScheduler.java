// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.thread;

import java.util.concurrent.Executor;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

public interface TaskScheduler<R extends Runnable> extends AutoCloseable
{
    String name();
    
    void schedule(final R p0);
    
    default void close() {
    }
    
    R wrapRunnable(final Runnable p0);
    
    default <Source> CompletableFuture<Source> scheduleWithResult(final Consumer<CompletableFuture<Source>> resultConsumer) {
        final CompletableFuture<Source> completableFuture = new CompletableFuture<Source>();
        this.schedule(this.wrapRunnable(() -> resultConsumer.accept(completableFuture)));
        return completableFuture;
    }
    
    default TaskScheduler<Runnable> wrapExecutor(final String name, final Executor executor) {
        return new TaskScheduler<Runnable>() {
            @Override
            public String name() {
                return name;
            }
            
            @Override
            public void schedule(final Runnable task) {
                executor.execute(task);
            }
            
            @Override
            public Runnable wrapRunnable(final Runnable runnable) {
                return runnable;
            }
            
            @Override
            public String toString() {
                return name;
            }
        };
    }
}
