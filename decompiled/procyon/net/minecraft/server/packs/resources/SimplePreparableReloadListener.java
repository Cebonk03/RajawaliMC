// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.packs.resources;

import net.minecraft.util.profiling.ProfilerFiller;
import java.util.concurrent.CompletionStage;
import java.util.function.Function;
import java.util.Objects;
import net.minecraft.util.profiling.Profiler;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

public abstract class SimplePreparableReloadListener<T> implements PreparableReloadListener
{
    @Override
    public final CompletableFuture<Void> reload(final SharedState state, final Executor backgroundExecutor, final PreparationBarrier preparation, final Executor gameExecutor) {
        final ResourceManager resourceManager = state.resourceManager();
        final CompletableFuture<Object> supplyAsync = CompletableFuture.supplyAsync(() -> this.prepare(resourceManager, Profiler.get()), backgroundExecutor);
        Objects.requireNonNull(preparation);
        return supplyAsync.thenCompose((Function<? super Object, ? extends CompletionStage<Object>>)preparation::wait).thenAcceptAsync(object -> this.apply(object, resourceManager, Profiler.get()), gameExecutor);
    }
    
    protected abstract T prepare(final ResourceManager p0, final ProfilerFiller p1);
    
    protected abstract void apply(final T p0, final ResourceManager p1, final ProfilerFiller p2);
}
