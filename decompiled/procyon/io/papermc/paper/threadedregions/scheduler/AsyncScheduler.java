// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.threadedregions.scheduler;

import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import org.jetbrains.annotations.NotNull;
import org.bukkit.plugin.Plugin;

public interface AsyncScheduler
{
    @NotNull
    ScheduledTask runNow(@NotNull final Plugin p0, @NotNull final Consumer<ScheduledTask> p1);
    
    @NotNull
    ScheduledTask runDelayed(@NotNull final Plugin p0, @NotNull final Consumer<ScheduledTask> p1, final long p2, @NotNull final TimeUnit p3);
    
    @NotNull
    ScheduledTask runAtFixedRate(@NotNull final Plugin p0, @NotNull final Consumer<ScheduledTask> p1, final long p2, final long p3, @NotNull final TimeUnit p4);
    
    void cancelTasks(@NotNull final Plugin p0);
}
