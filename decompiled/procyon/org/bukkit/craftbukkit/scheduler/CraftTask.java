// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.scheduler;

import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;
import java.util.function.Consumer;
import org.bukkit.scheduler.BukkitTask;

public class CraftTask implements BukkitTask, Runnable
{
    private volatile CraftTask next;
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
    public final long createdAt;
    
    CraftTask() {
        this(null, null, -1, -1L);
    }
    
    CraftTask(final Object task) {
        this(null, task, -1, -1L);
    }
    
    CraftTask(final Plugin plugin, final Object task, final int id, final long period) {
        this.next = null;
        this.createdAt = System.nanoTime();
        this.plugin = plugin;
        if (task instanceof Runnable) {
            this.rTask = (Runnable)task;
            this.cTask = null;
        }
        else if (task instanceof Consumer) {
            this.cTask = (Consumer)task;
            this.rTask = null;
        }
        else {
            if (task != null) {
                throw new AssertionError("Illegal task class " + String.valueOf(task));
            }
            this.rTask = null;
            this.cTask = null;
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
        }
        else {
            this.cTask.accept(this);
        }
    }
    
    long getCreatedAt() {
        return this.createdAt;
    }
    
    long getPeriod() {
        return this.period;
    }
    
    void setPeriod(final long period) {
        this.period = period;
    }
    
    long getNextRun() {
        return this.nextRun;
    }
    
    void setNextRun(final long nextRun) {
        this.nextRun = nextRun;
    }
    
    CraftTask getNext() {
        return this.next;
    }
    
    void setNext(final CraftTask next) {
        this.next = next;
    }
    
    Class<?> getTaskClass() {
        return (Class<?>)((this.rTask != null) ? this.rTask.getClass() : ((this.cTask != null) ? this.cTask.getClass() : null));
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
