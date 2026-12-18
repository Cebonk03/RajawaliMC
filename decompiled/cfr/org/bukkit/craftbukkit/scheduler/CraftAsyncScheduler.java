/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.scheduler;

import com.destroystokyo.paper.ServerSchedulerReportingWrapper;
import com.google.common.util.concurrent.ThreadFactoryBuilder;
import com.universeprojects.config.UniverseConfig;
import com.universeprojects.util.thread.Threads;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.SynchronousQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import net.minecraft.DefaultUncaughtExceptionHandlerWithName;
import net.minecraft.server.MinecraftServer;
import org.bukkit.craftbukkit.scheduler.CraftScheduler;
import org.bukkit.craftbukkit.scheduler.CraftTask;
import org.bukkit.plugin.Plugin;

public class CraftAsyncScheduler
extends CraftScheduler {
    private final ExecutorService executor = UniverseConfig.enableBukkitSchedulerVirtualThreads ? Threads.BUKKIT_SCHEDULER_EXECUTOR : new ThreadPoolExecutor(4, Integer.MAX_VALUE, 30L, TimeUnit.SECONDS, new SynchronousQueue<Runnable>(), new ThreadFactoryBuilder().setNameFormat("Craft Scheduler Thread - %1$d").setUncaughtExceptionHandler(new DefaultUncaughtExceptionHandlerWithName(MinecraftServer.LOGGER)).build());
    private final Executor management = Executors.newSingleThreadExecutor(new ThreadFactoryBuilder().setNameFormat("Craft Async Scheduler Management Thread").build());
    private final List<CraftTask> temp = new ArrayList<CraftTask>();
    private static transient /* synthetic */ String VMZoYdiHav = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    CraftAsyncScheduler() {
        super(true);
        ExecutorService executorService = this.executor;
        if (executorService instanceof ThreadPoolExecutor) {
            ThreadPoolExecutor executor = (ThreadPoolExecutor)executorService;
            executor.allowCoreThreadTimeOut(true);
            executor.prestartAllCoreThreads();
        }
    }

    @Override
    public void cancelTask(int taskId) {
        this.management.execute(() -> this.removeTask(taskId));
    }

    private synchronized void removeTask(int taskId) {
        this.parsePending();
        this.pending.removeIf(task -> {
            if (task.getTaskId() == taskId) {
                task.cancel0();
                return true;
            }
            return false;
        });
    }

    @Override
    public void mainThreadHeartbeat() {
        ++this.currentTick;
        this.management.execute(() -> this.runTasks(this.currentTick));
    }

    private synchronized void runTasks(int currentTick) {
        this.parsePending();
        while (!this.pending.isEmpty() && this.pending.peek().getNextRun() <= (long)currentTick) {
            long period;
            CraftTask task = (CraftTask)this.pending.remove();
            if (this.executeTask(task) && (period = task.getPeriod()) > 0L) {
                task.setNextRun((long)currentTick + period);
                this.temp.add(task);
            }
            this.parsePending();
        }
        this.pending.addAll(this.temp);
        this.temp.clear();
    }

    private boolean executeTask(CraftTask task) {
        if (CraftAsyncScheduler.isValid(task)) {
            this.runners.put(task.getTaskId(), task);
            this.executor.execute(new ServerSchedulerReportingWrapper(task));
            return true;
        }
        return false;
    }

    @Override
    public synchronized void cancelTasks(Plugin plugin) {
        this.parsePending();
        Iterator<CraftTask> iterator = this.pending.iterator();
        while (iterator.hasNext()) {
            CraftTask task = iterator.next();
            if (task.getTaskId() == -1 || plugin != null && !task.getOwner().equals(plugin)) continue;
            task.cancel0();
            iterator.remove();
        }
    }

    static boolean isValid(CraftTask runningTask) {
        return runningTask.getPeriod() >= -1L;
    }
}

