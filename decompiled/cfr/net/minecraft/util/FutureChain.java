/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.util;

import com.mojang.logging.LogUtils;
import java.util.concurrent.CancellationException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.Executor;
import java.util.function.Consumer;
import net.minecraft.util.TaskChainer;
import org.slf4j.Logger;

public class FutureChain
implements TaskChainer,
AutoCloseable {
    private static final Logger LOGGER = LogUtils.getLogger();
    private CompletableFuture<?> head = CompletableFuture.completedFuture(null);
    private final Executor executor;
    private volatile boolean closed;
    private static transient /* synthetic */ String MHYhhEdHSO = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public FutureChain(Executor executor) {
        this.executor = executor;
    }

    @Override
    public <T> void append(CompletableFuture<T> future, Consumer<T> consumer) {
        this.head = ((CompletableFuture)((CompletableFuture)this.head.thenCombine(future, (object, object1) -> object1)).thenAcceptAsync(object -> {
            if (!this.closed) {
                consumer.accept(object);
            }
        }, this.executor)).exceptionally(cause -> {
            if (cause instanceof CompletionException) {
                CompletionException completionException = (CompletionException)cause;
                cause = completionException.getCause();
            }
            if (cause instanceof CancellationException) {
                CancellationException cancellationException = (CancellationException)cause;
                throw cancellationException;
            }
            LOGGER.error("Chain link failed, continuing to next one", (Throwable)cause);
            return null;
        });
    }

    @Override
    public void close() {
        this.closed = true;
    }
}

