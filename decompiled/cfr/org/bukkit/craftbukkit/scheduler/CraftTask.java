/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.scheduler;

import java.util.function.Consumer;
import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;

public class CraftTask
implements BukkitTask,
Runnable {
    private volatile CraftTask next = null;
    public static final int ERROR = 0;
    public static final int NO_REPEATING = -1;
    public static final int CANCEL = -2;
    public static final int PROCESS_FOR_FUTURE = -3;
    public static final int DONE_FOR_FUTURE = -4;
    private volatile long period;
    public long nextRun;
    public final Runnable rTask;
    public final Consumer<BukkitTask> cTask;
    private final Plugin plugin;
    private final int id;
    public final long createdAt = System.nanoTime();
    private static transient /* synthetic */ String wdBdHKKsEp = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    CraftTask() {
        this(null, null, -1, -1L);
    }

    CraftTask(Object task) {
        this(null, task, -1, -1L);
    }

    CraftTask(Plugin plugin, Object task, int id, long period) {
        this.plugin = plugin;
        if (task instanceof Runnable) {
            this.rTask = (Runnable)task;
            this.cTask = null;
        } else if (task instanceof Consumer) {
            this.cTask = (Consumer)task;
            this.rTask = null;
        } else if (task == null) {
            this.rTask = null;
            this.cTask = null;
        } else {
            throw new AssertionError((Object)("Illegal task class " + String.valueOf(task)));
        }
        this.id = id;
        this.period = period;
    }

    @Override
    public final int getTaskId() {
        return this.id;
    }

    @Override
    public final Plugin getOwner() {
        return this.plugin;
    }

    @Override
    public boolean isSync() {
        return true;
    }

    @Override
    public void run() {
        if (this.rTask != null) {
            this.rTask.run();
        } else {
            this.cTask.accept(this);
        }
    }

    long getCreatedAt() {
        return this.createdAt;
    }

    long getPeriod() {
        return this.period;
    }

    void setPeriod(long period) {
        this.period = period;
    }

    long getNextRun() {
        return this.nextRun;
    }

    void setNextRun(long nextRun) {
        this.nextRun = nextRun;
    }

    CraftTask getNext() {
        return this.next;
    }

    void setNext(CraftTask next) {
        this.next = next;
    }

    Class<?> getTaskClass() {
        return this.rTask != null ? this.rTask.getClass() : (this.cTask != null ? this.cTask.getClass() : null);
    }

    @Override
    public boolean isCancelled() {
        return this.period == -2L;
    }

    @Override
    public void cancel() {
        Bukkit.getScheduler().cancelTask(this.id);
    }

    boolean cancel0() {
        this.setPeriod(-2L);
        return true;
    }
}

