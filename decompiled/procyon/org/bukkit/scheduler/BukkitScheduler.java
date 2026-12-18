// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.scheduler;

import java.util.concurrent.Executor;
import java.util.function.Consumer;
import java.util.List;
import java.util.concurrent.Future;
import java.util.concurrent.Callable;
import org.jetbrains.annotations.NotNull;
import org.bukkit.plugin.Plugin;

public interface BukkitScheduler
{
    int scheduleSyncDelayedTask(@NotNull final Plugin p0, @NotNull final Runnable p1, final long p2);
    
    @Deprecated(since = "1.7.10")
    int scheduleSyncDelayedTask(@NotNull final Plugin p0, @NotNull final BukkitRunnable p1, final long p2);
    
    int scheduleSyncDelayedTask(@NotNull final Plugin p0, @NotNull final Runnable p1);
    
    @Deprecated(since = "1.7.10")
    int scheduleSyncDelayedTask(@NotNull final Plugin p0, @NotNull final BukkitRunnable p1);
    
    int scheduleSyncRepeatingTask(@NotNull final Plugin p0, @NotNull final Runnable p1, final long p2, final long p3);
    
    @Deprecated(since = "1.7.10")
    int scheduleSyncRepeatingTask(@NotNull final Plugin p0, @NotNull final BukkitRunnable p1, final long p2, final long p3);
    
    @Deprecated(since = "1.4.5")
    int scheduleAsyncDelayedTask(@NotNull final Plugin p0, @NotNull final Runnable p1, final long p2);
    
    @Deprecated(since = "1.4.5")
    int scheduleAsyncDelayedTask(@NotNull final Plugin p0, @NotNull final Runnable p1);
    
    @Deprecated(since = "1.4.5")
    int scheduleAsyncRepeatingTask(@NotNull final Plugin p0, @NotNull final Runnable p1, final long p2, final long p3);
    
    @NotNull
     <T> Future<T> callSyncMethod(@NotNull final Plugin p0, @NotNull final Callable<T> p1);
    
    void cancelTask(final int p0);
    
    void cancelTasks(@NotNull final Plugin p0);
    
    boolean isCurrentlyRunning(final int p0);
    
    boolean isQueued(final int p0);
    
    @NotNull
    List<BukkitWorker> getActiveWorkers();
    
    @NotNull
    List<BukkitTask> getPendingTasks();
    
    @NotNull
    BukkitTask runTask(@NotNull final Plugin p0, @NotNull final Runnable p1) throws IllegalArgumentException;
    
    void runTask(@NotNull final Plugin p0, @NotNull final Consumer<? super BukkitTask> p1) throws IllegalArgumentException;
    
    @Deprecated(since = "1.7.10")
    @NotNull
    BukkitTask runTask(@NotNull final Plugin p0, @NotNull final BukkitRunnable p1) throws IllegalArgumentException;
    
    @NotNull
    BukkitTask runTaskAsynchronously(@NotNull final Plugin p0, @NotNull final Runnable p1) throws IllegalArgumentException;
    
    void runTaskAsynchronously(@NotNull final Plugin p0, @NotNull final Consumer<? super BukkitTask> p1) throws IllegalArgumentException;
    
    @Deprecated(since = "1.7.10")
    @NotNull
    BukkitTask runTaskAsynchronously(@NotNull final Plugin p0, @NotNull final BukkitRunnable p1) throws IllegalArgumentException;
    
    @NotNull
    BukkitTask runTaskLater(@NotNull final Plugin p0, @NotNull final Runnable p1, final long p2) throws IllegalArgumentException;
    
    void runTaskLater(@NotNull final Plugin p0, @NotNull final Consumer<? super BukkitTask> p1, final long p2) throws IllegalArgumentException;
    
    @Deprecated(since = "1.7.10")
    @NotNull
    BukkitTask runTaskLater(@NotNull final Plugin p0, @NotNull final BukkitRunnable p1, final long p2) throws IllegalArgumentException;
    
    @NotNull
    BukkitTask runTaskLaterAsynchronously(@NotNull final Plugin p0, @NotNull final Runnable p1, final long p2) throws IllegalArgumentException;
    
    void runTaskLaterAsynchronously(@NotNull final Plugin p0, @NotNull final Consumer<? super BukkitTask> p1, final long p2) throws IllegalArgumentException;
    
    @Deprecated(since = "1.7.10")
    @NotNull
    BukkitTask runTaskLaterAsynchronously(@NotNull final Plugin p0, @NotNull final BukkitRunnable p1, final long p2) throws IllegalArgumentException;
    
    @NotNull
    BukkitTask runTaskTimer(@NotNull final Plugin p0, @NotNull final Runnable p1, final long p2, final long p3) throws IllegalArgumentException;
    
    void runTaskTimer(@NotNull final Plugin p0, @NotNull final Consumer<? super BukkitTask> p1, final long p2, final long p3) throws IllegalArgumentException;
    
    @Deprecated(since = "1.7.10")
    @NotNull
    BukkitTask runTaskTimer(@NotNull final Plugin p0, @NotNull final BukkitRunnable p1, final long p2, final long p3) throws IllegalArgumentException;
    
    @NotNull
    BukkitTask runTaskTimerAsynchronously(@NotNull final Plugin p0, @NotNull final Runnable p1, final long p2, final long p3) throws IllegalArgumentException;
    
    void runTaskTimerAsynchronously(@NotNull final Plugin p0, @NotNull final Consumer<? super BukkitTask> p1, final long p2, final long p3) throws IllegalArgumentException;
    
    @Deprecated(since = "1.7.10")
    @NotNull
    BukkitTask runTaskTimerAsynchronously(@NotNull final Plugin p0, @NotNull final BukkitRunnable p1, final long p2, final long p3) throws IllegalArgumentException;
    
    @NotNull
    Executor getMainThreadExecutor(@NotNull final Plugin p0);
}
