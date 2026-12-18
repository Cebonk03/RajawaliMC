// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.scheduler;

import org.jetbrains.annotations.NotNull;
import org.bukkit.plugin.Plugin;
import org.bukkit.Bukkit;

public abstract class BukkitRunnable implements Runnable
{
    private BukkitTask task;
    
    public synchronized boolean isCancelled() throws IllegalStateException {
        this.checkScheduled();
        return this.task.isCancelled();
    }
    
    public synchronized void cancel() throws IllegalStateException {
        Bukkit.getScheduler().cancelTask(this.getTaskId());
    }
    
    @NotNull
    public synchronized BukkitTask runTask(@NotNull final Plugin plugin) throws IllegalArgumentException, IllegalStateException {
        this.checkNotYetScheduled();
        return this.setupTask(Bukkit.getScheduler().runTask(plugin, (Runnable)this));
    }
    
    @NotNull
    public synchronized BukkitTask runTaskAsynchronously(@NotNull final Plugin plugin) throws IllegalArgumentException, IllegalStateException {
        this.checkNotYetScheduled();
        return this.setupTask(Bukkit.getScheduler().runTaskAsynchronously(plugin, (Runnable)this));
    }
    
    @NotNull
    public synchronized BukkitTask runTaskLater(@NotNull final Plugin plugin, final long delay) throws IllegalArgumentException, IllegalStateException {
        this.checkNotYetScheduled();
        return this.setupTask(Bukkit.getScheduler().runTaskLater(plugin, (Runnable)this, delay));
    }
    
    @NotNull
    public synchronized BukkitTask runTaskLaterAsynchronously(@NotNull final Plugin plugin, final long delay) throws IllegalArgumentException, IllegalStateException {
        this.checkNotYetScheduled();
        return this.setupTask(Bukkit.getScheduler().runTaskLaterAsynchronously(plugin, (Runnable)this, delay));
    }
    
    @NotNull
    public synchronized BukkitTask runTaskTimer(@NotNull final Plugin plugin, final long delay, final long period) throws IllegalArgumentException, IllegalStateException {
        this.checkNotYetScheduled();
        return this.setupTask(Bukkit.getScheduler().runTaskTimer(plugin, (Runnable)this, delay, period));
    }
    
    @NotNull
    public synchronized BukkitTask runTaskTimerAsynchronously(@NotNull final Plugin plugin, final long delay, final long period) throws IllegalArgumentException, IllegalStateException {
        this.checkNotYetScheduled();
        return this.setupTask(Bukkit.getScheduler().runTaskTimerAsynchronously(plugin, (Runnable)this, delay, period));
    }
    
    public synchronized int getTaskId() throws IllegalStateException {
        this.checkScheduled();
        return this.task.getTaskId();
    }
    
    private void checkScheduled() {
        if (this.task == null) {
            throw new IllegalStateException("Not scheduled yet");
        }
    }
    
    private void checkNotYetScheduled() {
        if (this.task != null) {
            throw new IllegalStateException("Already scheduled as " + this.task.getTaskId());
        }
    }
    
    @NotNull
    private BukkitTask setupTask(@NotNull final BukkitTask task) {
        return this.task = task;
    }
}
