/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.threadedregions.scheduler;

import com.mojang.logging.LogUtils;
import io.papermc.paper.threadedregions.scheduler.AsyncScheduler;
import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.SynchronousQueue;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;
import java.util.logging.Level;
import org.bukkit.plugin.IllegalPluginAccessException;
import org.bukkit.plugin.Plugin;
import org.slf4j.Logger;

public final class FoliaAsyncScheduler
implements AsyncScheduler {
    private static final Logger LOGGER = LogUtils.getClassLogger();
    private final Executor executors = new ThreadPoolExecutor(Math.max(4, Runtime.getRuntime().availableProcessors() / 2), Integer.MAX_VALUE, 30L, TimeUnit.SECONDS, new SynchronousQueue<Runnable>(), new ThreadFactory(this){
        private final AtomicInteger idGenerator = new AtomicInteger();
        private static transient /* synthetic */ String ZgrPktQtzv = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        @Override
        public Thread newThread(Runnable run) {
            Thread ret = new Thread(run);
            ret.setName("Folia Async Scheduler Thread #" + this.idGenerator.getAndIncrement());
            ret.setPriority(4);
            ret.setUncaughtExceptionHandler((thread, thr) -> LOGGER.error("Uncaught exception in thread: " + thread.getName(), thr));
            return ret;
        }
    });
    private final ScheduledExecutorService timerThread = Executors.newSingleThreadScheduledExecutor(new ThreadFactory(this){
        private static transient /* synthetic */ String GCNfLBJhKF = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        @Override
        public Thread newThread(Runnable run) {
            Thread ret = new Thread(run);
            ret.setName("Folia Async Scheduler Thread Timer");
            ret.setPriority(6);
            ret.setUncaughtExceptionHandler((thread, thr) -> LOGGER.error("Uncaught exception in thread: " + thread.getName(), thr));
            return ret;
        }
    });
    private final Set<AsyncScheduledTask> tasks = ConcurrentHashMap.newKeySet();
    private static transient /* synthetic */ String EuVaeOdJGe = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public ScheduledTask runNow(Plugin plugin, Consumer<ScheduledTask> task) {
        Objects.requireNonNull(plugin, "Plugin may not be null");
        Objects.requireNonNull(task, "Task may not be null");
        if (!plugin.isEnabled()) {
            throw new IllegalPluginAccessException("Plugin attempted to register task while disabled");
        }
        AsyncScheduledTask ret = new AsyncScheduledTask(plugin, -1L, task, null, -1L);
        this.tasks.add(ret);
        this.executors.execute(ret);
        if (!plugin.isEnabled()) {
            ret.cancel();
        }
        return ret;
    }

    @Override
    public ScheduledTask runDelayed(Plugin plugin, Consumer<ScheduledTask> task, long delay, TimeUnit unit) {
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
    public ScheduledTask runAtFixedRate(Plugin plugin, Consumer<ScheduledTask> task, long initialDelay, long period, TimeUnit unit) {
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

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private AsyncScheduledTask scheduleTimerTask(Plugin plugin, Consumer<ScheduledTask> task, long initialDelay, long period, TimeUnit unit) {
        AsyncScheduledTask ret;
        AsyncScheduledTask asyncScheduledTask = ret = new AsyncScheduledTask(plugin, period <= 0L ? period : unit.toNanos(period), task, null, System.nanoTime() + unit.toNanos(initialDelay));
        synchronized (asyncScheduledTask) {
            ret.setDelay(this.timerThread.schedule(ret, initialDelay, unit));
            this.tasks.add(ret);
        }
        if (!plugin.isEnabled()) {
            ret.cancel();
        }
        return ret;
    }

    @Override
    public void cancelTasks(Plugin plugin) {
        Objects.requireNonNull(plugin, "Plugin may not be null");
        for (AsyncScheduledTask task : this.tasks) {
            if (task.plugin != plugin) continue;
            task.cancel();
        }
    }

    private final class AsyncScheduledTask
    implements ScheduledTask,
    Runnable {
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
        private static transient /* synthetic */ String oQCtqXRoOb = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        public AsyncScheduledTask(Plugin plugin, long repeatDelay, Consumer<ScheduledTask> run, ScheduledFuture<?> delay, long firstTarget) {
            this.plugin = plugin;
            this.repeatDelay = repeatDelay;
            this.run = run;
            this.delay = delay;
            this.state = delay == null ? 1 : 0;
            this.scheduleTarget = firstTarget;
        }

        private void setDelay(ScheduledFuture<?> delay) {
            this.delay = delay;
            this.state = delay == null ? 1 : 0;
        }

        /*
         * WARNING - Removed try catching itself - possible behaviour change.
         */
        @Override
        public void run() {
            boolean timer;
            boolean repeating = this.isRepeatingTask();
            AsyncScheduledTask asyncScheduledTask = this;
            synchronized (asyncScheduledTask) {
                if (this.state == 0) {
                    timer = true;
                    this.delay = null;
                    this.state = 1;
                } else {
                    if (this.state != 1) {
                        if (this.state != 5) {
                            throw new IllegalStateException("Wrong state: " + this.state);
                        }
                        return;
                    }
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
            catch (Throwable throwable) {
                this.plugin.getLogger().log(Level.WARNING, "Async task for " + this.plugin.getDescription().getFullName() + " generated an exception", throwable);
            }
            finally {
                boolean removeFromTasks = false;
                AsyncScheduledTask asyncScheduledTask2 = this;
                synchronized (asyncScheduledTask2) {
                    if (!repeating) {
                        removeFromTasks = true;
                        this.state = 4;
                    } else if (this.state != 3) {
                        this.state = 0;
                        long currTime = System.nanoTime();
                        long delay = Math.max(0L, this.scheduleTarget + this.repeatDelay - currTime);
                        this.scheduleTarget = currTime + delay;
                        this.delay = FoliaAsyncScheduler.this.timerThread.schedule(this, delay, TimeUnit.NANOSECONDS);
                    } else {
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

        /*
         * WARNING - Removed try catching itself - possible behaviour change.
         */
        @Override
        public ScheduledTask.CancelledState cancel() {
            ScheduledTask.CancelledState ret;
            ScheduledFuture<?> delay = null;
            AsyncScheduledTask asyncScheduledTask = this;
            synchronized (asyncScheduledTask) {
                switch (this.state) {
                    case 0: {
                        delay = this.delay;
                        this.delay = null;
                        this.state = 5;
                        ret = ScheduledTask.CancelledState.CANCELLED_BY_CALLER;
                        break;
                    }
                    case 1: {
                        this.state = 5;
                        ret = ScheduledTask.CancelledState.CANCELLED_BY_CALLER;
                        break;
                    }
                    case 2: {
                        if (!this.isRepeatingTask()) {
                            return ScheduledTask.CancelledState.RUNNING;
                        }
                        this.state = 3;
                        return ScheduledTask.CancelledState.NEXT_RUNS_CANCELLED;
                    }
                    case 3: {
                        return ScheduledTask.CancelledState.NEXT_RUNS_CANCELLED_ALREADY;
                    }
                    case 4: {
                        return ScheduledTask.CancelledState.ALREADY_EXECUTED;
                    }
                    case 5: {
                        return ScheduledTask.CancelledState.CANCELLED_ALREADY;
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
        public ScheduledTask.ExecutionState getExecutionState() {
            AsyncScheduledTask asyncScheduledTask = this;
            synchronized (asyncScheduledTask) {
                switch (this.state) {
                    case 0: 
                    case 1: {
                        return ScheduledTask.ExecutionState.IDLE;
                    }
                    case 2: {
                        return ScheduledTask.ExecutionState.RUNNING;
                    }
                    case 3: {
                        return ScheduledTask.ExecutionState.CANCELLED_RUNNING;
                    }
                    case 4: {
                        return ScheduledTask.ExecutionState.FINISHED;
                    }
                    case 5: {
                        return ScheduledTask.ExecutionState.CANCELLED;
                    }
                }
                throw new IllegalStateException("Unknown state: " + this.state);
            }
        }
    }
}

