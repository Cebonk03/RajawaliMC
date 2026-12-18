// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.threadedregions.scheduler;

import ca.spottedleaf.concurrentutil.util.ConcurrentUtil;
import java.util.logging.Level;
import java.lang.invoke.VarHandle;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.ArrayList;
import org.bukkit.plugin.IllegalPluginAccessException;
import java.util.function.Consumer;
import java.util.Objects;
import org.bukkit.plugin.Plugin;
import java.util.List;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;

public class FoliaGlobalRegionScheduler implements GlobalRegionScheduler
{
    private long tickCount;
    private final Object stateLock;
    private final Long2ObjectOpenHashMap<List<GlobalScheduledTask>> tasksByDeadline;
    
    public FoliaGlobalRegionScheduler() {
        this.tickCount = 0L;
        this.stateLock = new Object();
        this.tasksByDeadline = new Long2ObjectOpenHashMap<List<GlobalScheduledTask>>();
    }
    
    public void tick() {
        List<GlobalScheduledTask> run;
        synchronized (this.stateLock) {
            ++this.tickCount;
            if (this.tasksByDeadline.isEmpty()) {
                run = null;
            }
            else {
                run = this.tasksByDeadline.remove(this.tickCount);
            }
        }
        if (run == null) {
            return;
        }
        for (int i = 0, len = run.size(); i < len; ++i) {
            run.get(i).run();
        }
    }
    
    @Override
    public void execute(final Plugin plugin, final Runnable run) {
        Objects.requireNonNull(plugin, "Plugin may not be null");
        Objects.requireNonNull(run, "Runnable may not be null");
        this.run(plugin, task -> run.run());
    }
    
    @Override
    public ScheduledTask run(final Plugin plugin, final Consumer<ScheduledTask> task) {
        return this.runDelayed(plugin, task, 1L);
    }
    
    @Override
    public ScheduledTask runDelayed(final Plugin plugin, final Consumer<ScheduledTask> task, final long delayTicks) {
        Objects.requireNonNull(plugin, "Plugin may not be null");
        Objects.requireNonNull(task, "Task may not be null");
        if (delayTicks <= 0L) {
            throw new IllegalArgumentException("Delay ticks may not be <= 0");
        }
        if (!plugin.isEnabled()) {
            throw new IllegalPluginAccessException("Plugin attempted to register task while disabled");
        }
        final GlobalScheduledTask ret = new GlobalScheduledTask(plugin, -1L, task);
        this.scheduleInternal(ret, delayTicks);
        if (!plugin.isEnabled()) {
            ret.cancel();
        }
        return ret;
    }
    
    @Override
    public ScheduledTask runAtFixedRate(final Plugin plugin, final Consumer<ScheduledTask> task, final long initialDelayTicks, final long periodTicks) {
        Objects.requireNonNull(plugin, "Plugin may not be null");
        Objects.requireNonNull(task, "Task may not be null");
        if (initialDelayTicks <= 0L) {
            throw new IllegalArgumentException("Initial delay ticks may not be <= 0");
        }
        if (periodTicks <= 0L) {
            throw new IllegalArgumentException("Period ticks may not be <= 0");
        }
        if (!plugin.isEnabled()) {
            throw new IllegalPluginAccessException("Plugin attempted to register task while disabled");
        }
        final GlobalScheduledTask ret = new GlobalScheduledTask(plugin, periodTicks, task);
        this.scheduleInternal(ret, initialDelayTicks);
        if (!plugin.isEnabled()) {
            ret.cancel();
        }
        return ret;
    }
    
    @Override
    public void cancelTasks(final Plugin plugin) {
        Objects.requireNonNull(plugin, "Plugin may not be null");
        final List<GlobalScheduledTask> toCancel = new ArrayList<GlobalScheduledTask>();
        synchronized (this.stateLock) {
            for (final List<GlobalScheduledTask> tasks : this.tasksByDeadline.values()) {
                for (int i = 0, len = tasks.size(); i < len; ++i) {
                    final GlobalScheduledTask task = tasks.get(i);
                    if (task.plugin == plugin) {
                        toCancel.add(task);
                    }
                }
            }
        }
        for (int j = 0, len2 = toCancel.size(); j < len2; ++j) {
            toCancel.get(j).cancel();
        }
    }
    
    private void scheduleInternal(final GlobalScheduledTask task, final long delay) {
        synchronized (this.stateLock) {
            this.tasksByDeadline.computeIfAbsent(this.tickCount + delay, keyInMap -> new ArrayList()).add(task);
        }
    }
    
    private final class GlobalScheduledTask implements ScheduledTask, Runnable
    {
        private static final int STATE_IDLE = 0;
        private static final int STATE_EXECUTING = 1;
        private static final int STATE_EXECUTING_CANCELLED = 2;
        private static final int STATE_FINISHED = 3;
        private static final int STATE_CANCELLED = 4;
        private final Plugin plugin;
        private final long repeatDelay;
        private Consumer<ScheduledTask> run;
        private volatile int state;
        private static final VarHandle STATE_HANDLE;
        
        private GlobalScheduledTask(final Plugin plugin, final long repeatDelay, final Consumer<ScheduledTask> run) {
            this.plugin = plugin;
            this.repeatDelay = repeatDelay;
            this.run = run;
        }
        
        private final int getStateVolatile() {
            return GlobalScheduledTask.STATE_HANDLE.get(this);
        }
        
        private final int compareAndExchangeStateVolatile(final int expect, final int update) {
            return GlobalScheduledTask.STATE_HANDLE.compareAndExchange(this, expect, update);
        }
        
        private final void setStateVolatile(final int value) {
            GlobalScheduledTask.STATE_HANDLE.setVolatile(this, value);
        }
        
        @Override
        public void run() {
            final boolean repeating = this.isRepeatingTask();
            if (0 != this.compareAndExchangeStateVolatile(0, 1)) {
                return;
            }
            try {
                this.run.accept(this);
            }
            catch (final Throwable throwable) {
                this.plugin.getLogger().log(Level.WARNING, "Global task for " + this.plugin.getDescription().getFullName() + " generated an exception", throwable);
            }
            finally {
                boolean reschedule = false;
                if (!repeating) {
                    this.setStateVolatile(3);
                }
                else if (1 == this.compareAndExchangeStateVolatile(1, 0)) {
                    reschedule = true;
                }
                if (!reschedule) {
                    this.run = null;
                }
                else {
                    FoliaGlobalRegionScheduler.this.scheduleInternal(this, this.repeatDelay);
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
            int curr = this.getStateVolatile();
            while (true) {
                switch (curr) {
                    case 0: {
                        if (0 == (curr = this.compareAndExchangeStateVolatile(0, 4))) {
                            this.state = 4;
                            this.run = null;
                            return CancelledState.CANCELLED_BY_CALLER;
                        }
                        continue;
                    }
                    case 1: {
                        if (!this.isRepeatingTask()) {
                            return CancelledState.RUNNING;
                        }
                        if (1 == (curr = this.compareAndExchangeStateVolatile(1, 2))) {
                            return CancelledState.NEXT_RUNS_CANCELLED;
                        }
                        continue;
                    }
                    case 2: {
                        return CancelledState.NEXT_RUNS_CANCELLED_ALREADY;
                    }
                    case 3: {
                        return CancelledState.ALREADY_EXECUTED;
                    }
                    case 4: {
                        return CancelledState.CANCELLED_ALREADY;
                    }
                    default: {
                        throw new IllegalStateException("Unknown state: " + curr);
                    }
                }
            }
        }
        
        @Override
        public ExecutionState getExecutionState() {
            final int state = this.getStateVolatile();
            switch (state) {
                case 0: {
                    return ExecutionState.IDLE;
                }
                case 1: {
                    return ExecutionState.RUNNING;
                }
                case 2: {
                    return ExecutionState.CANCELLED_RUNNING;
                }
                case 3: {
                    return ExecutionState.FINISHED;
                }
                case 4: {
                    return ExecutionState.CANCELLED;
                }
                default: {
                    throw new IllegalStateException("Unknown state: " + state);
                }
            }
        }
        
        static {
            STATE_HANDLE = ConcurrentUtil.getVarHandle(GlobalScheduledTask.class, "state", Integer.TYPE);
        }
    }
}
