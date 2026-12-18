// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.thread;

import com.mojang.logging.LogUtils;
import com.google.common.collect.ImmutableList;
import net.minecraft.util.profiling.metrics.MetricCategory;
import net.minecraft.util.profiling.metrics.MetricSampler;
import java.util.List;
import java.util.concurrent.RejectedExecutionException;
import net.minecraft.util.Util;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicReference;
import org.slf4j.Logger;
import net.minecraft.util.profiling.metrics.ProfilerMeasured;

public abstract class AbstractConsecutiveExecutor<T extends Runnable> implements ProfilerMeasured, TaskScheduler<T>, Runnable
{
    private static final Logger LOGGER;
    private final AtomicReference<Status> status;
    private final StrictQueue<T> queue;
    private final Executor executor;
    private final String name;
    
    public AbstractConsecutiveExecutor(final StrictQueue<T> queue, final Executor executor, final String name) {
        this.status = new AtomicReference<Status>(Status.SLEEPING);
        this.executor = executor;
        this.queue = queue;
        this.name = name;
    }
    
    private boolean canBeScheduled() {
        return !this.isClosed() && !this.queue.isEmpty();
    }
    
    @Override
    public void close() {
        this.status.set(Status.CLOSED);
    }
    
    private boolean pollTask() {
        if (!this.isRunning()) {
            return false;
        }
        final Runnable runnable = this.queue.pop();
        if (runnable == null) {
            return false;
        }
        Util.runNamed(runnable, this.name);
        return true;
    }
    
    @Override
    public void run() {
        try {
            this.pollTask();
        }
        finally {
            this.setSleeping();
            this.registerForExecution();
        }
    }
    
    public void runAll() {
        try {
            while (this.pollTask()) {}
        }
        finally {
            this.setSleeping();
            this.registerForExecution();
        }
    }
    
    @Override
    public void schedule(final T task) {
        this.queue.push(task);
        this.registerForExecution();
    }
    
    private void registerForExecution() {
        if (this.canBeScheduled() && this.setRunning()) {
            try {
                this.executor.execute(this);
            }
            catch (final RejectedExecutionException var4) {
                try {
                    this.executor.execute(this);
                }
                catch (final RejectedExecutionException var5) {
                    AbstractConsecutiveExecutor.LOGGER.error("Could not schedule ConsecutiveExecutor", var5);
                }
            }
        }
    }
    
    public int size() {
        return this.queue.size();
    }
    
    public boolean hasWork() {
        return this.isRunning() && !this.queue.isEmpty();
    }
    
    @Override
    public String toString() {
        return this.name + " " + String.valueOf(this.status.get()) + " " + this.queue.isEmpty();
    }
    
    @Override
    public String name() {
        return this.name;
    }
    
    @Override
    public List<MetricSampler> profiledMetrics() {
        return ImmutableList.of(MetricSampler.create(this.name + "-queue-size", MetricCategory.CONSECUTIVE_EXECUTORS, this::size));
    }
    
    private boolean setRunning() {
        return this.status.compareAndSet(Status.SLEEPING, Status.RUNNING);
    }
    
    private void setSleeping() {
        this.status.compareAndSet(Status.RUNNING, Status.SLEEPING);
    }
    
    private boolean isRunning() {
        return this.status.get() == Status.RUNNING;
    }
    
    private boolean isClosed() {
        return this.status.get() == Status.CLOSED;
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
    
    enum Status
    {
        SLEEPING, 
        RUNNING, 
        CLOSED;
    }
}
