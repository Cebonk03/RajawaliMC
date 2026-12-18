// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.packs.resources;

import java.util.concurrent.CompletionStage;
import java.util.Iterator;
import net.minecraft.util.Util;
import java.util.ArrayList;
import java.util.Objects;
import java.util.Collection;
import java.util.HashSet;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.Set;
import java.util.List;
import net.minecraft.util.Unit;
import java.util.concurrent.CompletableFuture;

public class SimpleReloadInstance<S> implements ReloadInstance
{
    private static final int PREPARATION_PROGRESS_WEIGHT = 2;
    private static final int EXTRA_RELOAD_PROGRESS_WEIGHT = 2;
    private static final int LISTENER_PROGRESS_WEIGHT = 1;
    final CompletableFuture<Unit> allPreparations;
    private CompletableFuture<List<S>> allDone;
    final Set<PreparableReloadListener> preparingListeners;
    private final int listenerCount;
    private final AtomicInteger startedTasks;
    private final AtomicInteger finishedTasks;
    private final AtomicInteger startedReloads;
    private final AtomicInteger finishedReloads;
    
    public static ReloadInstance of(final ResourceManager resourceManager, final List<PreparableReloadListener> listeners, final Executor backgroundExecutor, final Executor gameExecutor, final CompletableFuture<Unit> alsoWaitedFor) {
        final SimpleReloadInstance<Void> simpleReloadInstance = new SimpleReloadInstance<Void>(listeners);
        simpleReloadInstance.startTasks(backgroundExecutor, gameExecutor, resourceManager, listeners, StateFactory.SIMPLE, alsoWaitedFor);
        return simpleReloadInstance;
    }
    
    protected SimpleReloadInstance(final List<PreparableReloadListener> preparingListeners) {
        this.allPreparations = new CompletableFuture<Unit>();
        this.startedTasks = new AtomicInteger();
        this.finishedTasks = new AtomicInteger();
        this.startedReloads = new AtomicInteger();
        this.finishedReloads = new AtomicInteger();
        this.listenerCount = preparingListeners.size();
        this.preparingListeners = new HashSet<PreparableReloadListener>(preparingListeners);
    }
    
    protected void startTasks(final Executor backgroundExecutor, final Executor gameExecutor, final ResourceManager resourceManager, final List<PreparableReloadListener> listeners, final StateFactory<S> stateFactory, final CompletableFuture<?> alsoWaitedFor) {
        this.allDone = this.prepareTasks(backgroundExecutor, gameExecutor, resourceManager, listeners, stateFactory, alsoWaitedFor);
    }
    
    protected CompletableFuture<List<S>> prepareTasks(final Executor backgroundExecutor, final Executor gameExecutor, final ResourceManager resourceManager, final List<PreparableReloadListener> listeners, final StateFactory<S> stateFactory, final CompletableFuture<?> alsoWaitedFor) {
        final Executor executor = runnable -> {
            this.startedTasks.incrementAndGet();
            backgroundExecutor.execute(() -> {
                runnable.run();
                this.finishedTasks.incrementAndGet();
            });
            return;
        };
        final Executor executor2 = runnable -> {
            this.startedReloads.incrementAndGet();
            gameExecutor.execute(() -> {
                runnable.run();
                this.finishedReloads.incrementAndGet();
            });
            return;
        };
        this.startedTasks.incrementAndGet();
        final AtomicInteger finishedTasks = this.finishedTasks;
        Objects.requireNonNull(finishedTasks);
        alsoWaitedFor.thenRun(finishedTasks::incrementAndGet);
        final PreparableReloadListener.SharedState sharedState = new PreparableReloadListener.SharedState(resourceManager);
        listeners.forEach(preparableReloadListener1 -> preparableReloadListener1.prepareSharedState(sharedState));
        CompletableFuture<?> completableFuture = alsoWaitedFor;
        final List<CompletableFuture<S>> list = new ArrayList<CompletableFuture<S>>();
        for (final PreparableReloadListener preparableReloadListener : listeners) {
            final PreparableReloadListener.PreparationBarrier preparationBarrier = this.createBarrierForListener(preparableReloadListener, completableFuture, gameExecutor);
            final CompletableFuture<S> completableFuture2 = stateFactory.create(sharedState, preparationBarrier, preparableReloadListener, executor, executor2);
            list.add(completableFuture2);
            completableFuture = completableFuture2;
        }
        return Util.sequenceFailFast((List<? extends CompletableFuture<? extends S>>)list);
    }
    
    private PreparableReloadListener.PreparationBarrier createBarrierForListener(final PreparableReloadListener listener, final CompletableFuture<?> alsoWaitedFor, final Executor executor) {
        return new PreparableReloadListener.PreparationBarrier() {
            @Override
            public <T> CompletableFuture<T> wait(final T backgroundResult) {
                executor.execute(() -> {
                    final Object val$listener = listener;
                    SimpleReloadInstance.this.preparingListeners.remove(listener);
                    if (SimpleReloadInstance.this.preparingListeners.isEmpty()) {
                        SimpleReloadInstance.this.allPreparations.complete(Unit.INSTANCE);
                    }
                    return;
                });
                return SimpleReloadInstance.this.allPreparations.thenCombine((CompletionStage<?>)alsoWaitedFor, (unit, object) -> backgroundResult);
            }
        };
    }
    
    @Override
    public CompletableFuture<?> done() {
        return Objects.requireNonNull(this.allDone, "not started");
    }
    
    @Override
    public float getActualProgress() {
        final int i = this.listenerCount - this.preparingListeners.size();
        final float f = (float)weightProgress(this.finishedTasks.get(), this.finishedReloads.get(), i);
        final float f2 = (float)weightProgress(this.startedTasks.get(), this.startedReloads.get(), this.listenerCount);
        return f / f2;
    }
    
    private static int weightProgress(final int tasks, final int reloads, final int listeners) {
        return tasks * 2 + reloads * 2 + listeners * 1;
    }
    
    public static ReloadInstance create(final ResourceManager resourceManager, final List<PreparableReloadListener> listeners, final Executor backgroundExecutor, final Executor gameExecutor, final CompletableFuture<Unit> alsoWaitedFor, final boolean profiled) {
        return profiled ? ProfiledReloadInstance.of(resourceManager, listeners, backgroundExecutor, gameExecutor, alsoWaitedFor) : of(resourceManager, listeners, backgroundExecutor, gameExecutor, alsoWaitedFor);
    }
    
    @FunctionalInterface
    protected interface StateFactory<S>
    {
        public static final StateFactory<Void> SIMPLE = (state, preparationBarrier, listener, backgroundExecutor, gameExecutor) -> listener.reload(state, backgroundExecutor, preparationBarrier, gameExecutor);
        
        CompletableFuture<S> create(final PreparableReloadListener.SharedState p0, final PreparableReloadListener.PreparationBarrier p1, final PreparableReloadListener p2, final Executor p3, final Executor p4);
    }
}
