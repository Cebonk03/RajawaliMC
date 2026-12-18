// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.threadedregions.scheduler;

import java.util.function.Consumer;
import org.bukkit.Location;
import org.bukkit.World;
import org.jetbrains.annotations.NotNull;
import org.bukkit.plugin.Plugin;

public interface RegionScheduler
{
    void execute(@NotNull final Plugin p0, @NotNull final World p1, final int p2, final int p3, @NotNull final Runnable p4);
    
    default void execute(@NotNull final Plugin plugin, @NotNull final Location location, @NotNull final Runnable run) {
        this.execute(plugin, location.getWorld(), location.getBlockX() >> 4, location.getBlockZ() >> 4, run);
    }
    
    @NotNull
    ScheduledTask run(@NotNull final Plugin p0, @NotNull final World p1, final int p2, final int p3, @NotNull final Consumer<ScheduledTask> p4);
    
    @NotNull
    default ScheduledTask run(@NotNull final Plugin plugin, @NotNull final Location location, @NotNull final Consumer<ScheduledTask> task) {
        return this.run(plugin, location.getWorld(), location.getBlockX() >> 4, location.getBlockZ() >> 4, task);
    }
    
    @NotNull
    ScheduledTask runDelayed(@NotNull final Plugin p0, @NotNull final World p1, final int p2, final int p3, @NotNull final Consumer<ScheduledTask> p4, final long p5);
    
    @NotNull
    default ScheduledTask runDelayed(@NotNull final Plugin plugin, @NotNull final Location location, @NotNull final Consumer<ScheduledTask> task, final long delayTicks) {
        return this.runDelayed(plugin, location.getWorld(), location.getBlockX() >> 4, location.getBlockZ() >> 4, task, delayTicks);
    }
    
    @NotNull
    ScheduledTask runAtFixedRate(@NotNull final Plugin p0, @NotNull final World p1, final int p2, final int p3, @NotNull final Consumer<ScheduledTask> p4, final long p5, final long p6);
    
    @NotNull
    default ScheduledTask runAtFixedRate(@NotNull final Plugin plugin, @NotNull final Location location, @NotNull final Consumer<ScheduledTask> task, final long initialDelayTicks, final long periodTicks) {
        return this.runAtFixedRate(plugin, location.getWorld(), location.getBlockX() >> 4, location.getBlockZ() >> 4, task, initialDelayTicks, periodTicks);
    }
}
