// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.scheduler;

import java.util.concurrent.Executor;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.plugin.IllegalPluginAccessException;
import org.bukkit.event.Event;
import com.destroystokyo.paper.exception.ServerException;
import com.destroystokyo.paper.event.server.ServerExceptionEvent;
import com.destroystokyo.paper.exception.ServerSchedulerException;
import org.bukkit.Bukkit;
import java.util.logging.Level;
import java.util.Collection;
import org.bukkit.scheduler.BukkitWorker;
import com.google.common.base.Preconditions;
import java.util.Iterator;
import java.util.concurrent.Future;
import java.util.concurrent.Callable;
import java.util.Map;
import java.util.function.Consumer;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.plugin.Plugin;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.concurrent.ConcurrentHashMap;
import java.util.List;
import java.util.PriorityQueue;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.IntUnaryOperator;
import org.bukkit.scheduler.BukkitScheduler;

public class CraftScheduler implements BukkitScheduler
{
    private static final int START_ID = 1;
    private static final IntUnaryOperator INCREMENT_IDS;
    private final AtomicInteger ids;
    private volatile CraftTask head;
    private final AtomicReference<CraftTask> tail;
    final PriorityQueue<CraftTask> pending;
    private final List<CraftTask> temp;
    final ConcurrentHashMap<Integer, CraftTask> runners;
    private volatile CraftTask currentTask;
    volatile int currentTick;
    private static final int RECENT_TICKS;
    private final CraftScheduler asyncScheduler;
    private final boolean isAsyncScheduler;
    
    public CraftScheduler() {
        this(false);
    }
    
    public CraftScheduler(final boolean isAsync) {
        this.ids = new AtomicInteger(1);
        this.head = new CraftTask();
        this.tail = new AtomicReference<CraftTask>(this.head);
        this.pending = new PriorityQueue<CraftTask>(10, new Comparator<CraftTask>() {
            @Override
            public int compare(final CraftTask o1, final CraftTask o2) {
                final long a = o1.nextRun;
                final long b = o2.nextRun;
                if (a < b) {
                    return -1;
                }
                if (a > b) {
                    return 1;
                }
                final long c = o1.createdAt;
                final long d = o2.createdAt;
                if (c < d) {
                    return -1;
                }
                if (c > d) {
                    return 1;
                }
                return 0;
            }
        });
        this.temp = new ArrayList<CraftTask>();
        this.runners = new ConcurrentHashMap<Integer, CraftTask>();
        this.currentTask = null;
        this.currentTick = -1;
        this.isAsyncScheduler = isAsync;
        if (isAsync) {
            this.asyncScheduler = this;
        }
        else {
            this.asyncScheduler = new CraftAsyncScheduler();
        }
    }
    
    @Override
    public int scheduleSyncDelayedTask(final Plugin plugin, final Runnable task) {
        return this.scheduleSyncDelayedTask(plugin, task, 0L);
    }
    
    @Override
    public BukkitTask runTask(final Plugin plugin, final Runnable runnable) {
        return this.runTaskLater(plugin, runnable, 0L);
    }
    
    @Override
    public void runTask(final Plugin plugin, final Consumer<? super BukkitTask> task) throws IllegalArgumentException {
        this.runTaskLater(plugin, task, 0L);
    }
    
    @Deprecated
    @Override
    public int scheduleAsyncDelayedTask(final Plugin plugin, final Runnable task) {
        return this.scheduleAsyncDelayedTask(plugin, task, 0L);
    }
    
    @Override
    public BukkitTask runTaskAsynchronously(final Plugin plugin, final Runnable runnable) {
        return this.runTaskLaterAsynchronously(plugin, runnable, 0L);
    }
    
    @Override
    public void runTaskAsynchronously(final Plugin plugin, final Consumer<? super BukkitTask> task) throws IllegalArgumentException {
        this.runTaskLaterAsynchronously(plugin, task, 0L);
    }
    
    @Override
    public int scheduleSyncDelayedTask(final Plugin plugin, final Runnable task, final long delay) {
        return this.scheduleSyncRepeatingTask(plugin, task, delay, -1L);
    }
    
    @Override
    public BukkitTask runTaskLater(final Plugin plugin, final Runnable runnable, final long delay) {
        return this.runTaskTimer(plugin, runnable, delay, -1L);
    }
    
    @Override
    public void runTaskLater(final Plugin plugin, final Consumer<? super BukkitTask> task, final long delay) throws IllegalArgumentException {
        this.runTaskTimer(plugin, task, delay, -1L);
    }
    
    @Deprecated
    @Override
    public int scheduleAsyncDelayedTask(final Plugin plugin, final Runnable task, final long delay) {
        return this.scheduleAsyncRepeatingTask(plugin, task, delay, -1L);
    }
    
    @Override
    public BukkitTask runTaskLaterAsynchronously(final Plugin plugin, final Runnable runnable, final long delay) {
        return this.runTaskTimerAsynchronously(plugin, runnable, delay, -1L);
    }
    
    @Override
    public void runTaskLaterAsynchronously(final Plugin plugin, final Consumer<? super BukkitTask> task, final long delay) throws IllegalArgumentException {
        this.runTaskTimerAsynchronously(plugin, task, delay, -1L);
    }
    
    @Override
    public void runTaskTimerAsynchronously(final Plugin plugin, final Consumer<? super BukkitTask> task, final long delay, final long period) throws IllegalArgumentException {
        this.runTaskTimerAsynchronously(plugin, (Object)task, delay, period);
    }
    
    @Override
    public int scheduleSyncRepeatingTask(final Plugin plugin, final Runnable runnable, final long delay, final long period) {
        return this.runTaskTimer(plugin, runnable, delay, period).getTaskId();
    }
    
    @Override
    public BukkitTask runTaskTimer(final Plugin plugin, final Runnable runnable, final long delay, final long period) {
        return this.runTaskTimer(plugin, (Object)runnable, delay, period);
    }
    
    @Override
    public void runTaskTimer(final Plugin plugin, final Consumer<? super BukkitTask> task, final long delay, final long period) throws IllegalArgumentException {
        this.runTaskTimer(plugin, (Object)task, delay, period);
    }
    
    public BukkitTask runTaskTimer(final Plugin plugin, final Object runnable, long delay, long period) {
        validate(plugin, runnable);
        if (delay < 0L) {
            delay = 0L;
        }
        if (period == 0L) {
            period = 1L;
        }
        else if (period < -1L) {
            period = -1L;
        }
        return this.handle(new CraftTask(plugin, runnable, this.nextId(), period), delay);
    }
    
    @Deprecated
    @Override
    public int scheduleAsyncRepeatingTask(final Plugin plugin, final Runnable runnable, final long delay, final long period) {
        return this.runTaskTimerAsynchronously(plugin, runnable, delay, period).getTaskId();
    }
    
    @Override
    public BukkitTask runTaskTimerAsynchronously(final Plugin plugin, final Runnable runnable, final long delay, final long period) {
        return this.runTaskTimerAsynchronously(plugin, (Object)runnable, delay, period);
    }
    
    public BukkitTask runTaskTimerAsynchronously(final Plugin plugin, final Object runnable, long delay, long period) {
        validate(plugin, runnable);
        if (delay < 0L) {
            delay = 0L;
        }
        if (period == 0L) {
            period = 1L;
        }
        else if (period < -1L) {
            period = -1L;
        }
        return this.handle(new CraftAsyncTask(this.asyncScheduler.runners, plugin, runnable, this.nextId(), period), delay);
    }
    
    @Override
    public <T> Future<T> callSyncMethod(final Plugin plugin, final Callable<T> task) {
        validate(plugin, task);
        final CraftFuture<T> future = new CraftFuture<T>(task, plugin, this.nextId());
        this.handle(future, 0L);
        return future;
    }
    
    @Override
    public void cancelTask(final int taskId) {
        if (taskId <= 0) {
            return;
        }
        if (!this.isAsyncScheduler) {
            this.asyncScheduler.cancelTask(taskId);
        }
        CraftTask task = this.runners.get(taskId);
        if (task != null) {
            task.cancel0();
        }
        task = new CraftTask(new Runnable() {
            @Override
            public void run() {
                if (!this.check(CraftScheduler.this.temp)) {
                    this.check(CraftScheduler.this.pending);
                }
            }
            
            private boolean check(final Iterable<CraftTask> collection) {
                final Iterator<CraftTask> tasks = collection.iterator();
                while (tasks.hasNext()) {
                    final CraftTask task = tasks.next();
                    if (task.getTaskId() == taskId) {
                        task.cancel0();
                        tasks.remove();
                        if (task.isSync()) {
                            CraftScheduler.this.runners.remove(taskId);
                        }
                        return true;
                    }
                }
                return false;
            }
        });
        this.handle(task, 0L);
        for (CraftTask taskPending = this.head.getNext(); taskPending != null; taskPending = taskPending.getNext()) {
            if (taskPending == task) {
                return;
            }
            if (taskPending.getTaskId() == taskId) {
                taskPending.cancel0();
            }
        }
    }
    
    @Override
    public void cancelTasks(final Plugin plugin) {
        Preconditions.checkArgument(plugin != null, (Object)"Cannot cancel tasks of null plugin");
        if (!this.isAsyncScheduler) {
            this.asyncScheduler.cancelTasks(plugin);
        }
        final CraftTask task = new CraftTask(new Runnable() {
            @Override
            public void run() {
                this.check(CraftScheduler.this.pending);
                this.check(CraftScheduler.this.temp);
            }
            
            void check(final Iterable<CraftTask> collection) {
                final Iterator<CraftTask> tasks = collection.iterator();
                while (tasks.hasNext()) {
                    final CraftTask task = tasks.next();
                    if (task.getOwner().equals(plugin)) {
                        task.cancel0();
                        tasks.remove();
                        if (!task.isSync()) {
                            continue;
                        }
                        CraftScheduler.this.runners.remove(task.getTaskId());
                    }
                }
            }
        });
        this.handle(task, 0L);
        for (CraftTask taskPending = this.head.getNext(); taskPending != null && taskPending != task; taskPending = taskPending.getNext()) {
            if (taskPending.getTaskId() != -1 && taskPending.getOwner().equals(plugin)) {
                taskPending.cancel0();
            }
        }
        for (final CraftTask runner : this.runners.values()) {
            if (runner.getOwner().equals(plugin)) {
                runner.cancel0();
            }
        }
    }
    
    @Override
    public boolean isCurrentlyRunning(final int taskId) {
        if (!this.isAsyncScheduler && this.asyncScheduler.isCurrentlyRunning(taskId)) {
            return true;
        }
        final CraftTask task = this.runners.get(taskId);
        if (task == null) {
            return false;
        }
        if (task.isSync()) {
            return task == this.currentTask;
        }
        final CraftAsyncTask asyncTask = (CraftAsyncTask)task;
        synchronized (asyncTask.getWorkers()) {
            return !asyncTask.getWorkers().isEmpty();
        }
    }
    
    @Override
    public boolean isQueued(final int taskId) {
        if (taskId <= 0) {
            return false;
        }
        if (!this.isAsyncScheduler && this.asyncScheduler.isQueued(taskId)) {
            return true;
        }
        for (CraftTask task = this.head.getNext(); task != null; task = task.getNext()) {
            if (task.getTaskId() == taskId) {
                return task.getPeriod() >= -1L;
            }
        }
        CraftTask task = this.runners.get(taskId);
        return task != null && task.getPeriod() >= -1L;
    }
    
    @Override
    public List<BukkitWorker> getActiveWorkers() {
        if (!this.isAsyncScheduler) {
            return this.asyncScheduler.getActiveWorkers();
        }
        final ArrayList<BukkitWorker> workers = new ArrayList<BukkitWorker>();
        for (final CraftTask taskObj : this.runners.values()) {
            if (taskObj.isSync()) {
                continue;
            }
            final CraftAsyncTask task = (CraftAsyncTask)taskObj;
            synchronized (task.getWorkers()) {
                workers.addAll(task.getWorkers());
            }
        }
        return workers;
    }
    
    @Override
    public List<BukkitTask> getPendingTasks() {
        final ArrayList<CraftTask> truePending = new ArrayList<CraftTask>();
        for (CraftTask task = this.head.getNext(); task != null; task = task.getNext()) {
            if (task.getTaskId() != -1) {
                truePending.add(task);
            }
        }
        final ArrayList<BukkitTask> pending = new ArrayList<BukkitTask>();
        for (final CraftTask task2 : this.runners.values()) {
            if (task2.getPeriod() >= -1L) {
                pending.add(task2);
            }
        }
        for (final CraftTask task2 : truePending) {
            if (task2.getPeriod() >= -1L && !pending.contains(task2)) {
                pending.add(task2);
            }
        }
        if (!this.isAsyncScheduler) {
            pending.addAll(this.asyncScheduler.getPendingTasks());
        }
        return pending;
    }
    
    public void mainThreadHeartbeat() {
        ++this.currentTick;
        if (!this.isAsyncScheduler) {
            this.asyncScheduler.mainThreadHeartbeat();
        }
        final List<CraftTask> temp = this.temp;
        this.parsePending();
        while (this.isReady(this.currentTick)) {
            final CraftTask task = this.pending.remove();
            if (task.getPeriod() < -1L) {
                if (task.isSync()) {
                    this.runners.remove(task.getTaskId(), task);
                }
                this.parsePending();
            }
            else {
                if (task.isSync()) {
                    this.currentTask = task;
                    try {
                        task.run();
                    }
                    catch (final Throwable throwable) {
                        final String logMessage = String.format("Task #%s for %s generated an exception", task.getTaskId(), task.getOwner().getDescription().getFullName());
                        task.getOwner().getLogger().log(Level.WARNING, logMessage, throwable);
                        Bukkit.getServer().getPluginManager().callEvent(new ServerExceptionEvent(new ServerSchedulerException(logMessage, throwable, task)));
                    }
                    finally {
                        this.currentTask = null;
                    }
                    this.parsePending();
                }
                else {
                    task.getOwner().getLogger().log(Level.SEVERE, "Unexpected Async Task in the Sync Scheduler. Report this to Paper");
                }
                final long period = task.getPeriod();
                if (period > 0L) {
                    task.setNextRun(this.currentTick + period);
                    temp.add(task);
                }
                else {
                    if (!task.isSync()) {
                        continue;
                    }
                    this.runners.remove(task.getTaskId());
                }
            }
        }
        this.pending.addAll((Collection<?>)temp);
        temp.clear();
    }
    
    protected void addTask(final CraftTask task) {
        final CraftTask tailTask = this.tail.getAndSet(task);
        tailTask.setNext(task);
    }
    
    protected CraftTask handle(final CraftTask task, final long delay) {
        if (!this.isAsyncScheduler && !task.isSync()) {
            this.asyncScheduler.handle(task, delay);
            return task;
        }
        task.setNextRun(this.currentTick + delay);
        this.addTask(task);
        return task;
    }
    
    private static void validate(final Plugin plugin, final Object task) {
        Preconditions.checkArgument(plugin != null, (Object)"Plugin cannot be null");
        Preconditions.checkArgument(task instanceof Runnable || task instanceof Consumer || task instanceof Callable, (Object)"Task must be Runnable, Consumer, or Callable");
        if (!plugin.isEnabled()) {
            throw new IllegalPluginAccessException("Plugin attempted to register task while disabled");
        }
    }
    
    private int nextId() {
        Preconditions.checkArgument(this.runners.size() < Integer.MAX_VALUE, "There are already %s tasks scheduled! Cannot schedule more", Integer.MAX_VALUE);
        int id;
        do {
            id = this.ids.updateAndGet(CraftScheduler.INCREMENT_IDS);
        } while (this.runners.containsKey(id));
        return id;
    }
    
    void parsePending() {
        CraftTask head = this.head;
        CraftTask task = head.getNext();
        CraftTask lastTask = head;
        while (task != null) {
            if (task.getTaskId() == -1) {
                task.run();
            }
            else if (task.getPeriod() >= -1L) {
                this.pending.add(task);
                this.runners.put(task.getTaskId(), task);
            }
            task = (lastTask = task).getNext();
        }
        for (task = head; task != lastTask; task = head) {
            head = task.getNext();
            task.setNext(null);
        }
        this.head = lastTask;
    }
    
    private boolean isReady(final int currentTick) {
        return !this.pending.isEmpty() && this.pending.peek().getNextRun() <= currentTick;
    }
    
    @Override
    public String toString() {
        return "";
    }
    
    @Deprecated
    @Override
    public int scheduleSyncDelayedTask(final Plugin plugin, final BukkitRunnable task, final long delay) {
        throw new UnsupportedOperationException("Use BukkitRunnable#runTaskLater(Plugin, long)");
    }
    
    @Deprecated
    @Override
    public int scheduleSyncDelayedTask(final Plugin plugin, final BukkitRunnable task) {
        throw new UnsupportedOperationException("Use BukkitRunnable#runTask(Plugin)");
    }
    
    @Deprecated
    @Override
    public int scheduleSyncRepeatingTask(final Plugin plugin, final BukkitRunnable task, final long delay, final long period) {
        throw new UnsupportedOperationException("Use BukkitRunnable#runTaskTimer(Plugin, long, long)");
    }
    
    @Deprecated
    @Override
    public BukkitTask runTask(final Plugin plugin, final BukkitRunnable task) throws IllegalArgumentException {
        throw new UnsupportedOperationException("Use BukkitRunnable#runTask(Plugin)");
    }
    
    @Deprecated
    @Override
    public BukkitTask runTaskAsynchronously(final Plugin plugin, final BukkitRunnable task) throws IllegalArgumentException {
        throw new UnsupportedOperationException("Use BukkitRunnable#runTaskAsynchronously(Plugin)");
    }
    
    @Deprecated
    @Override
    public BukkitTask runTaskLater(final Plugin plugin, final BukkitRunnable task, final long delay) throws IllegalArgumentException {
        throw new UnsupportedOperationException("Use BukkitRunnable#runTaskLater(Plugin, long)");
    }
    
    @Deprecated
    @Override
    public BukkitTask runTaskLaterAsynchronously(final Plugin plugin, final BukkitRunnable task, final long delay) throws IllegalArgumentException {
        throw new UnsupportedOperationException("Use BukkitRunnable#runTaskLaterAsynchronously(Plugin, long)");
    }
    
    @Deprecated
    @Override
    public BukkitTask runTaskTimer(final Plugin plugin, final BukkitRunnable task, final long delay, final long period) throws IllegalArgumentException {
        throw new UnsupportedOperationException("Use BukkitRunnable#runTaskTimer(Plugin, long, long)");
    }
    
    @Deprecated
    @Override
    public BukkitTask runTaskTimerAsynchronously(final Plugin plugin, final BukkitRunnable task, final long delay, final long period) throws IllegalArgumentException {
        throw new UnsupportedOperationException("Use BukkitRunnable#runTaskTimerAsynchronously(Plugin, long, long)");
    }
    
    @Override
    public Executor getMainThreadExecutor(final Plugin plugin) {
        Preconditions.checkArgument(plugin != null, (Object)"Plugin cannot be null");
        return command -> {
            Preconditions.checkArgument(command != null, (Object)"Command cannot be null");
            this.runTask(plugin, command);
        };
    }
    
    static {
        INCREMENT_IDS = (previous -> {
            if (previous == Integer.MAX_VALUE) {
                return 1;
            }
            else {
                return previous + 1;
            }
        });
        RECENT_TICKS = 30;
    }
}
