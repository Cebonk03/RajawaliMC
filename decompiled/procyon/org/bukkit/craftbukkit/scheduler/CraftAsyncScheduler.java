// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.scheduler;

import java.util.Iterator;
import org.bukkit.plugin.Plugin;
import com.destroystokyo.paper.ServerSchedulerReportingWrapper;
import java.util.Collection;
import java.util.ArrayList;
import java.util.concurrent.Executors;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import net.minecraft.DefaultUncaughtExceptionHandlerWithName;
import net.minecraft.server.MinecraftServer;
import com.google.common.util.concurrent.ThreadFactoryBuilder;
import java.util.concurrent.SynchronousQueue;
import java.util.concurrent.TimeUnit;
import com.universeprojects.util.thread.Threads;
import com.universeprojects.config.UniverseConfig;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;

public class CraftAsyncScheduler extends CraftScheduler
{
    private final ExecutorService executor;
    private final Executor management;
    private final List<CraftTask> temp;
    
    CraftAsyncScheduler() {
        super(true);
        this.executor = (UniverseConfig.enableBukkitSchedulerVirtualThreads ? Threads.BUKKIT_SCHEDULER_EXECUTOR : new ThreadPoolExecutor(4, Integer.MAX_VALUE, 30L, TimeUnit.SECONDS, new SynchronousQueue<Runnable>(), new ThreadFactoryBuilder().setNameFormat("Craft Scheduler Thread - %1$d").setUncaughtExceptionHandler(new DefaultUncaughtExceptionHandlerWithName(MinecraftServer.LOGGER)).build()));
        this.management = Executors.newSingleThreadExecutor(new ThreadFactoryBuilder().setNameFormat("Craft Async Scheduler Management Thread").build());
        this.temp = new ArrayList<CraftTask>();
        final ExecutorService executor2 = this.executor;
        if (executor2 instanceof final ThreadPoolExecutor executor) {
            executor.allowCoreThreadTimeOut(true);
            executor.prestartAllCoreThreads();
        }
    }
    
    @Override
    public void cancelTask(final int taskId) {
        this.management.execute(() -> this.removeTask(taskId));
    }
    
    private synchronized void removeTask(final int taskId) {
        this.parsePending();
        super.pending.removeIf(task -> {
            if (task.getTaskId() == taskId) {
                task.cancel0();
                return true;
            }
            else {
                return false;
            }
        });
    }
    
    @Override
    public void mainThreadHeartbeat() {
        ++super.currentTick;
        this.management.execute(() -> this.runTasks(super.currentTick));
    }
    
    private synchronized void runTasks(final int currentTick) {
        this.parsePending();
        while (!super.pending.isEmpty() && super.pending.peek().getNextRun() <= currentTick) {
            final CraftTask task = super.pending.remove();
            if (this.executeTask(task)) {
                final long period = task.getPeriod();
                if (period > 0L) {
                    task.setNextRun(currentTick + period);
                    this.temp.add(task);
                }
            }
            this.parsePending();
        }
        super.pending.addAll(this.temp);
        this.temp.clear();
    }
    
    private boolean executeTask(final CraftTask task) {
        if (isValid(task)) {
            super.runners.put(task.getTaskId(), task);
            this.executor.execute(new ServerSchedulerReportingWrapper(task));
            return true;
        }
        return false;
    }
    
    @Override
    public synchronized void cancelTasks(final Plugin plugin) {
        this.parsePending();
        final Iterator<CraftTask> iterator = super.pending.iterator();
        while (iterator.hasNext()) {
            final CraftTask task = iterator.next();
            if (task.getTaskId() != -1 && (plugin == null || task.getOwner().equals(plugin))) {
                task.cancel0();
                iterator.remove();
            }
        }
    }
    
    static boolean isValid(final CraftTask runningTask) {
        return runningTask.getPeriod() >= -1L;
    }
}
