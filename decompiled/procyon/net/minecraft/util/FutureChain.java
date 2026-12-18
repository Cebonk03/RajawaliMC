// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util;

import com.mojang.logging.LogUtils;
import java.util.concurrent.CancellationException;
import java.util.concurrent.CompletionException;
import java.util.concurrent.CompletionStage;
import java.util.function.Consumer;
import java.util.concurrent.Executor;
import java.util.concurrent.CompletableFuture;
import org.slf4j.Logger;

public class FutureChain implements TaskChainer, AutoCloseable
{
    private static final Logger LOGGER;
    private CompletableFuture<?> head;
    private final Executor executor;
    private volatile boolean closed;
    
    public FutureChain(final Executor executor) {
        this.head = CompletableFuture.completedFuture((Object)null);
        this.executor = executor;
    }
    
    @Override
    public <T> void append(final CompletableFuture<T> future, final Consumer<T> consumer) {
        this.head = this.head.thenCombine((CompletionStage<?>)future, (object, object1) -> object1).thenAcceptAsync(object -> {
            if (!this.closed) {
                consumer.accept(object);
            }
        }, this.executor).exceptionally(cause -> {
            if (cause instanceof final CompletionException completionException) {
                cause = completionException.getCause();
            }
            if (cause instanceof final CancellationException cancellationException) {
                throw cancellationException;
            }
            else {
                FutureChain.LOGGER.error("Chain link failed, continuing to next one", cause);
                return null;
            }
        });
    }
    
    @Override
    public void close() {
        this.closed = true;
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
}
