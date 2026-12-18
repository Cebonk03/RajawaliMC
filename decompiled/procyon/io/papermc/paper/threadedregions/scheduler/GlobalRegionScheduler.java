// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.threadedregions.scheduler;

import java.util.function.Consumer;
import org.jetbrains.annotations.NotNull;
import org.bukkit.plugin.Plugin;

public interface GlobalRegionScheduler
{
    void execute(@NotNull final Plugin p0, @NotNull final Runnable p1);
    
    @NotNull
    ScheduledTask run(@NotNull final Plugin p0, @NotNull final Consumer<ScheduledTask> p1);
    
    @NotNull
    ScheduledTask runDelayed(@NotNull final Plugin p0, @NotNull final Consumer<ScheduledTask> p1, final long p2);
    
    @NotNull
    ScheduledTask runAtFixedRate(@NotNull final Plugin p0, @NotNull final Consumer<ScheduledTask> p1, final long p2, final long p3);
    
    void cancelTasks(@NotNull final Plugin p0);
}
