// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.threadedregions.scheduler;

import java.util.function.Consumer;
import org.bukkit.World;
import org.jetbrains.annotations.NotNull;
import org.bukkit.plugin.Plugin;

public final class FallbackRegionScheduler implements RegionScheduler
{
    @Override
    public void execute(@NotNull final Plugin plugin, @NotNull final World world, final int chunkX, final int chunkZ, @NotNull final Runnable run) {
        plugin.getServer().getGlobalRegionScheduler().execute(plugin, run);
    }
    
    @NotNull
    @Override
    public ScheduledTask run(@NotNull final Plugin plugin, @NotNull final World world, final int chunkX, final int chunkZ, @NotNull final Consumer<ScheduledTask> task) {
        return plugin.getServer().getGlobalRegionScheduler().run(plugin, task);
    }
    
    @NotNull
    @Override
    public ScheduledTask runDelayed(@NotNull final Plugin plugin, @NotNull final World world, final int chunkX, final int chunkZ, @NotNull final Consumer<ScheduledTask> task, final long delayTicks) {
        return plugin.getServer().getGlobalRegionScheduler().runDelayed(plugin, task, delayTicks);
    }
    
    @NotNull
    @Override
    public ScheduledTask runAtFixedRate(@NotNull final Plugin plugin, @NotNull final World world, final int chunkX, final int chunkZ, @NotNull final Consumer<ScheduledTask> task, final long initialDelayTicks, final long periodTicks) {
        return plugin.getServer().getGlobalRegionScheduler().runAtFixedRate(plugin, task, initialDelayTicks, periodTicks);
    }
}
