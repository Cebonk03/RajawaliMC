// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.thread;

import net.minecraft.ReportedException;
import com.google.common.collect.ImmutableList;
import net.minecraft.util.profiling.metrics.MetricCategory;
import net.minecraft.util.profiling.metrics.MetricSampler;
import java.util.List;
import com.mojang.jtracy.Zone;
import com.mojang.logging.LogUtils;
import com.mojang.jtracy.TracyClient;
import net.minecraft.SharedConstants;
import java.util.function.BooleanSupplier;
import java.util.concurrent.locks.LockSupport;
import javax.annotation.CheckReturnValue;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;
import com.google.common.collect.Queues;
import java.util.Queue;
import org.slf4j.Logger;
import java.util.concurrent.Executor;
import net.minecraft.util.profiling.metrics.ProfilerMeasured;

public abstract class BlockableEventLoop<R extends Runnable> implements ProfilerMeasured, TaskScheduler<R>, Executor
{
    public static final long BLOCK_TIME_NANOS = 100000L;
    private final String name;
    private static final Logger LOGGER;
    private final Queue<R> pendingRunnables;
    private int blockingCount;
    
    protected BlockableEventLoop(final String name) {
        this.pendingRunnables = (Queue<R>)Queues.newConcurrentLinkedQueue();
        this.name = name;
    }
    
    public final void executeAllRecentInternalTasks() {
        for (int pending = this.pendingRunnables.size(), i = 0; i < pending; ++i) {
            final R run = this.pendingRunnables.poll();
            if (run == null) {
                break;
            }
            this.doRunTask(run);
        }
    }
    
    protected abstract boolean shouldRun(final R p0);
    
    public boolean isSameThread() {
        return Thread.currentThread() == this.getRunningThread();
    }
    
    protected abstract Thread getRunningThread();
    
    protected boolean scheduleExecutables() {
        return !this.isSameThread();
    }
    
    public int getPendingTasksCount() {
        return this.pendingRunnables.size();
    }
    
    @Override
    public String name() {
        return this.name;
    }
    
    public <V> CompletableFuture<V> submit(final Supplier<V> supplier) {
        return this.scheduleExecutables() ? CompletableFuture.supplyAsync(supplier, this) : CompletableFuture.completedFuture(supplier.get());
    }
    
    private CompletableFuture<Void> submitAsync(final Runnable task) {
        return CompletableFuture.supplyAsync(() -> {
            task.run();
            return null;
        }, this);
    }
    
    @CheckReturnValue
    public CompletableFuture<Void> submit(final Runnable task) {
        if (this.scheduleExecutables()) {
            return this.submitAsync(task);
        }
        task.run();
        return CompletableFuture.completedFuture((Void)null);
    }
    
    public void executeBlocking(final Runnable task) {
        if (!this.isSameThread()) {
            this.submitAsync(task).join();
        }
        else {
            task.run();
        }
    }
    
    public void scheduleOnMain(final Runnable runnable) {
        this.schedule(this.wrapRunnable(runnable));
    }
    
    @Override
    public void schedule(final R task) {
        this.pendingRunnables.add(task);
        LockSupport.unpark(this.getRunningThread());
    }
    
    @Override
    public void execute(final Runnable task) {
        final R runnable = this.wrapRunnable(task);
        if (this.scheduleExecutables()) {
            this.schedule(runnable);
        }
        else {
            this.doRunTask(runnable);
        }
    }
    
    public void executeIfPossible(final Runnable task) {
        this.execute(task);
    }
    
    protected void dropAllTasks() {
        this.pendingRunnables.clear();
    }
    
    protected void runAllTasks() {
        while (this.pollTask()) {}
    }
    
    protected boolean shouldRunAllTasks() {
        return this.blockingCount > 0;
    }
    
    public boolean pollTask() {
        final R runnable = this.pendingRunnables.peek();
        if (runnable == null) {
            return false;
        }
        if (!this.shouldRunAllTasks() && !this.shouldRun(runnable)) {
            return false;
        }
        this.doRunTask(this.pendingRunnables.remove());
        return true;
    }
    
    public void managedBlock(final BooleanSupplier isDone) {
        ++this.blockingCount;
        try {
            while (!isDone.getAsBoolean()) {
                if (!this.pollTask()) {
                    this.waitForTasks();
                }
            }
        }
        finally {
            --this.blockingCount;
        }
    }
    
    protected void waitForTasks() {
        Thread.yield();
        LockSupport.parkNanos("waiting for tasks", 100000L);
    }
    
    protected void doRunTask(final R task) {
        try (final Zone zone = TracyClient.beginZone("Task", SharedConstants.IS_RUNNING_IN_IDE)) {
            task.run();
        }
        catch (final Exception var7) {
            BlockableEventLoop.LOGGER.error(LogUtils.FATAL_MARKER, "Error executing task on {}", this.name(), var7);
            if (isNonRecoverable(var7)) {
                throw var7;
            }
        }
    }
    
    @Override
    public List<MetricSampler> profiledMetrics() {
        return ImmutableList.of(MetricSampler.create(this.name + "-pending-tasks", MetricCategory.EVENT_LOOPS, this::getPendingTasksCount));
    }
    
    public static boolean isNonRecoverable(final Throwable error) {
        boolean nonRecoverable;
        if (error instanceof final ReportedException reportedException) {
            nonRecoverable = isNonRecoverable(reportedException.getCause());
        }
        else {
            nonRecoverable = (error instanceof OutOfMemoryError || error instanceof StackOverflowError);
        }
        return nonRecoverable;
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
}
