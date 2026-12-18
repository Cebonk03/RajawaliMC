// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.threadedregions.scheduler;

import java.util.logging.Level;
import com.mojang.logging.LogUtils;
import java.util.Iterator;
import java.util.concurrent.ScheduledFuture;
import org.bukkit.plugin.IllegalPluginAccessException;
import java.util.Objects;
import java.util.function.Consumer;
import org.bukkit.plugin.Plugin;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.SynchronousQueue;
import java.util.concurrent.TimeUnit;
import java.util.Set;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.Executor;
import org.slf4j.Logger;

public final class FoliaAsyncScheduler implements AsyncScheduler
{
    private static final Logger LOGGER;
    private final Executor executors;
    private final ScheduledExecutorService timerThread;
    private final Set<AsyncScheduledTask> tasks;
    
    public FoliaAsyncScheduler() {
        this.executors = new ThreadPoolExecutor(Math.max(4, Runtime.getRuntime().availableProcessors() / 2), Integer.MAX_VALUE, 30L, TimeUnit.SECONDS, new SynchronousQueue<Runnable>(), new ThreadFactory() {
            private final AtomicInteger idGenerator = new AtomicInteger();
            
            @Override
            public Thread newThread(final Runnable run) {
                final Thread ret = new Thread(run);
                ret.setName("Folia Async Scheduler Thread #" + this.idGenerator.getAndIncrement());
                ret.setPriority(4);
                ret.setUncaughtExceptionHandler((thread, thr) -> FoliaAsyncScheduler.LOGGER.error("Uncaught exception in thread: " + thread.getName(), thr));
                return ret;
            }
        });
        this.timerThread = Executors.newSingleThreadScheduledExecutor(new ThreadFactory() {
            @Override
            public Thread newThread(final Runnable run) {
                final Thread ret = new Thread(run);
                ret.setName("Folia Async Scheduler Thread Timer");
                ret.setPriority(6);
                ret.setUncaughtExceptionHandler((thread, thr) -> FoliaAsyncScheduler.LOGGER.error("Uncaught exception in thread: " + thread.getName(), thr));
                return ret;
            }
        });
        this.tasks = (Set<AsyncScheduledTask>)ConcurrentHashMap.newKeySet();
    }
    
    @Override
    public ScheduledTask runNow(final Plugin plugin, final Consumer<ScheduledTask> task) {
        Objects.requireNonNull(plugin, "Plugin may not be null");
        Objects.requireNonNull(task, "Task may not be null");
        if (!plugin.isEnabled()) {
            throw new IllegalPluginAccessException("Plugin attempted to register task while disabled");
        }
        final AsyncScheduledTask ret = new AsyncScheduledTask(plugin, -1L, task, null, -1L);
        this.tasks.add(ret);
        this.executors.execute(ret);
        if (!plugin.isEnabled()) {
            ret.cancel();
        }
        return ret;
    }
    
    @Override
    public ScheduledTask runDelayed(final Plugin plugin, final Consumer<ScheduledTask> task, final long delay, final TimeUnit unit) {
        Objects.requireNonNull(plugin, "Plugin may not be null");
        Objects.requireNonNull(task, "Task may not be null");
        Objects.requireNonNull(unit, "Time unit may not be null");
        if (delay < 0L) {
            throw new IllegalArgumentException("Delay may not be < 0");
        }
        if (!plugin.isEnabled()) {
            throw new IllegalPluginAccessException("Plugin attempted to register task while disabled");
        }
        return this.scheduleTimerTask(plugin, task, delay, -1L, unit);
    }
    
    @Override
    public ScheduledTask runAtFixedRate(final Plugin plugin, final Consumer<ScheduledTask> task, final long initialDelay, final long period, final TimeUnit unit) {
        Objects.requireNonNull(plugin, "Plugin may not be null");
        Objects.requireNonNull(task, "Task may not be null");
        Objects.requireNonNull(unit, "Time unit may not be null");
        if (initialDelay < 0L) {
            throw new IllegalArgumentException("Initial delay may not be < 0");
        }
        if (period <= 0L) {
            throw new IllegalArgumentException("Period may not be <= 0");
        }
        if (!plugin.isEnabled()) {
            throw new IllegalPluginAccessException("Plugin attempted to register task while disabled");
        }
        return this.scheduleTimerTask(plugin, task, initialDelay, period, unit);
    }
    
    private AsyncScheduledTask scheduleTimerTask(final Plugin plugin, final Consumer<ScheduledTask> task, final long initialDelay, final long period, final TimeUnit unit) {
        final AsyncScheduledTask ret = new AsyncScheduledTask(plugin, (period <= 0L) ? period : unit.toNanos(period), task, null, System.nanoTime() + unit.toNanos(initialDelay));
        synchronized (ret) {
            ret.setDelay(this.timerThread.schedule(ret, initialDelay, unit));
            this.tasks.add(ret);
        }
        if (!plugin.isEnabled()) {
            ret.cancel();
        }
        return ret;
    }
    
    @Override
    public void cancelTasks(final Plugin plugin) {
        Objects.requireNonNull(plugin, "Plugin may not be null");
        for (final AsyncScheduledTask task : this.tasks) {
            if (task.plugin == plugin) {
                task.cancel();
            }
        }
    }
    
    static {
        LOGGER = LogUtils.getClassLogger();
    }
    
    private final class AsyncScheduledTask implements ScheduledTask, Runnable
    {
        private static final int STATE_ON_TIMER = 0;
        private static final int STATE_SCHEDULED_EXECUTOR = 1;
        private static final int STATE_EXECUTING = 2;
        private static final int STATE_EXECUTING_CANCELLED = 3;
        private static final int STATE_FINISHED = 4;
        private static final int STATE_CANCELLED = 5;
        private final Plugin plugin;
        private final long repeatDelay;
        private Consumer<ScheduledTask> run;
        private ScheduledFuture<?> delay;
        private int state;
        private long scheduleTarget;
        
        public AsyncScheduledTask(final Plugin plugin, final long repeatDelay, final Consumer<ScheduledTask> run, final ScheduledFuture<?> delay, final long firstTarget) {
            this.plugin = plugin;
            this.repeatDelay = repeatDelay;
            this.run = run;
            this.delay = delay;
            this.state = ((delay == null) ? 1 : 0);
            this.scheduleTarget = firstTarget;
        }
        
        private void setDelay(final ScheduledFuture<?> delay) {
            this.delay = delay;
            this.state = ((delay == null) ? 1 : 0);
        }
        
        @Override
        public void run() {
            final boolean repeating = this.isRepeatingTask();
            boolean timer;
            synchronized (this) {
                if (this.state == 0) {
                    timer = true;
                    this.delay = null;
                    this.state = 1;
                }
                else if (this.state != 1) {
                    if (this.state != 5) {
                        throw new IllegalStateException("Wrong state: " + this.state);
                    }
                    return;
                }
                else {
                    timer = false;
                    this.state = 2;
                }
            }
            if (timer) {
                FoliaAsyncScheduler.this.executors.execute(this);
                return;
            }
            try {
                this.run.accept(this);
            }
            catch (final Throwable throwable) {
                this.plugin.getLogger().log(Level.WARNING, "Async task for " + this.plugin.getDescription().getFullName() + " generated an exception", throwable);
            }
            finally {
                boolean removeFromTasks = false;
                synchronized (this) {
                    if (!repeating) {
                        removeFromTasks = true;
                        this.state = 4;
                    }
                    else if (this.state != 3) {
                        this.state = 0;
                        final long currTime = System.nanoTime();
                        final long delay = Math.max(0L, this.scheduleTarget + this.repeatDelay - currTime);
                        this.scheduleTarget = currTime + delay;
                        this.delay = FoliaAsyncScheduler.this.timerThread.schedule(this, delay, TimeUnit.NANOSECONDS);
                    }
                    else {
                        removeFromTasks = true;
                    }
                }
                if (removeFromTasks) {
                    this.run = null;
                    FoliaAsyncScheduler.this.tasks.remove(this);
                }
            }
        }
        
        @Override
        public Plugin getOwningPlugin() {
            return this.plugin;
        }
        
        @Override
        public boolean isRepeatingTask() {
            return this.repeatDelay > 0L;
        }
        
        @Override
        public CancelledState cancel() {
            ScheduledFuture<?> delay = null;
            CancelledState ret = null;
            synchronized (this) {
                switch (this.state) {
                    case 0: {
                        delay = this.delay;
                        this.delay = null;
                        this.state = 5;
                        ret = CancelledState.CANCELLED_BY_CALLER;
                        break;
                    }
                    case 1: {
                        this.state = 5;
                        ret = CancelledState.CANCELLED_BY_CALLER;
                        break;
                    }
                    case 2: {
                        if (!this.isRepeatingTask()) {
                            return CancelledState.RUNNING;
                        }
                        this.state = 3;
                        return CancelledState.NEXT_RUNS_CANCELLED;
                    }
                    case 3: {
                        return CancelledState.NEXT_RUNS_CANCELLED_ALREADY;
                    }
                    case 4: {
                        return CancelledState.ALREADY_EXECUTED;
                    }
                    case 5: {
                        return CancelledState.CANCELLED_ALREADY;
                    }
                    default: {
                        throw new IllegalStateException("Unknown state: " + this.state);
                    }
                }
            }
            if (delay != null) {
                delay.cancel(false);
            }
            this.run = null;
            FoliaAsyncScheduler.this.tasks.remove(this);
            return ret;
        }
        
        @Override
        public ExecutionState getExecutionState() {
            synchronized (this) {
                switch (this.state) {
                    case 0:
                    case 1: {
                        return ExecutionState.IDLE;
                    }
                    case 2: {
                        return ExecutionState.RUNNING;
                    }
                    case 3: {
                        return ExecutionState.CANCELLED_RUNNING;
                    }
                    case 4: {
                        return ExecutionState.FINISHED;
                    }
                    case 5: {
                        return ExecutionState.CANCELLED;
                    }
                    default: {
                        throw new IllegalStateException("Unknown state: " + this.state);
                    }
                }
            }
        }
    }
}
