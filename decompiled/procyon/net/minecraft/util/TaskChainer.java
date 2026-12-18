// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util;

import com.mojang.logging.LogUtils;
import java.util.function.Consumer;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import org.slf4j.Logger;

@FunctionalInterface
public interface TaskChainer
{
    public static final Logger LOGGER = LogUtils.getLogger();
    
    default TaskChainer immediate(final Executor executor) {
        return new TaskChainer() {
            @Override
            public <T> void append(final CompletableFuture<T> future, final Consumer<T> consumer) {
                future.thenAcceptAsync((Consumer<? super T>)consumer, executor).exceptionally(throwable -> {
                    TaskChainer$1.LOGGER.error("Task failed", throwable);
                    return null;
                });
            }
        };
    }
    
    default void append(final Runnable task) {
        this.append((CompletableFuture<Object>)CompletableFuture.completedFuture((T)null), object -> task.run());
    }
    
     <T> void append(final CompletableFuture<T> p0, final Consumer<T> p1);
}
