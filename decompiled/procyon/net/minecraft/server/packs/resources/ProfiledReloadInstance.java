// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.packs.resources;

import com.mojang.logging.LogUtils;
import java.util.Iterator;
import java.util.concurrent.TimeUnit;
import net.minecraft.util.Util;
import java.util.function.Function;
import java.util.concurrent.atomic.AtomicLong;
import net.minecraft.util.Unit;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.List;
import com.google.common.base.Stopwatch;
import org.slf4j.Logger;

public class ProfiledReloadInstance extends SimpleReloadInstance<State>
{
    private static final Logger LOGGER;
    private final Stopwatch total;
    
    public static ReloadInstance of(final ResourceManager resourceManager, final List<PreparableReloadListener> listeners, final Executor backgroundExecutor, final Executor gameExecutor, final CompletableFuture<Unit> alsoWaitedFor) {
        final ProfiledReloadInstance profiledReloadInstance = new ProfiledReloadInstance(listeners);
        profiledReloadInstance.startTasks(backgroundExecutor, gameExecutor, resourceManager, listeners, (state, preparationBarrier, listener, backgroundExecutor1, gameExecutor1) -> {
            final AtomicLong atomicLong = new AtomicLong();
            final AtomicLong atomicLong2 = new AtomicLong();
            final AtomicLong atomicLong3 = new AtomicLong();
            final AtomicLong atomicLong4 = new AtomicLong();
            final CompletableFuture<Void> completableFuture = listener.reload(state, profiledExecutor(backgroundExecutor1, atomicLong, atomicLong2, listener.getName()), preparationBarrier, profiledExecutor(gameExecutor1, atomicLong3, atomicLong4, listener.getName()));
            return (CompletableFuture<State>)completableFuture.thenApplyAsync(_void -> {
                ProfiledReloadInstance.LOGGER.debug("Finished reloading {}", listener.getName());
                return new State(listener.getName(), atomicLong, atomicLong1, atomicLong2, atomicLong3);
            }, gameExecutor);
        }, alsoWaitedFor);
        return profiledReloadInstance;
    }
    
    private ProfiledReloadInstance(final List<PreparableReloadListener> preparingListeners) {
        super(preparingListeners);
        (this.total = Stopwatch.createUnstarted()).start();
    }
    
    @Override
    protected CompletableFuture<List<State>> prepareTasks(final Executor backgroundExecutor, final Executor gameExecutor, final ResourceManager resourceManager, final List<PreparableReloadListener> listeners, final StateFactory<State> stateFactory, final CompletableFuture<?> alsoWaitedFor) {
        return super.prepareTasks(backgroundExecutor, gameExecutor, resourceManager, listeners, stateFactory, alsoWaitedFor).thenApplyAsync((Function<? super List<State>, ? extends List<State>>)this::finish, gameExecutor);
    }
    
    private static Executor profiledExecutor(final Executor executor, final AtomicLong timeTaken, final AtomicLong timesRun, final String name) {
        return runnable -> executor.execute(() -> {
            final long nanos = Util.getNanos();
            runnable.run();
            timeTaken.addAndGet(Util.getNanos() - nanos);
            timesRun.incrementAndGet();
        });
    }
    
    private List<State> finish(final List<State> states) {
        this.total.stop();
        long l = 0L;
        ProfiledReloadInstance.LOGGER.info("Resource reload finished after {} ms", (Object)this.total.elapsed(TimeUnit.MILLISECONDS));
        for (final State state : states) {
            final long l2 = TimeUnit.NANOSECONDS.toMillis(state.preparationNanos.get());
            final long l3 = state.preparationCount.get();
            final long l4 = TimeUnit.NANOSECONDS.toMillis(state.reloadNanos.get());
            final long l5 = state.reloadCount.get();
            final long l6 = l2 + l4;
            final long l7 = l3 + l5;
            final String string = state.name;
            ProfiledReloadInstance.LOGGER.info("{} took approximately {} tasks/{} ms ({} tasks/{} ms preparing, {} tasks/{} ms applying)", string, l7, l6, l3, l2, l5, l4);
            l += l4;
        }
        ProfiledReloadInstance.LOGGER.info("Total blocking time: {} ms", (Object)l);
        return states;
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
    
    record State(String name, AtomicLong preparationNanos, AtomicLong preparationCount, AtomicLong reloadNanos, AtomicLong reloadCount) {}
}
