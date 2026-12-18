// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.threadedregions.scheduler;

import java.util.function.Consumer;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;
import org.bukkit.plugin.Plugin;

public interface EntityScheduler
{
    boolean execute(@NotNull final Plugin p0, @NotNull final Runnable p1, @Nullable final Runnable p2, final long p3);
    
    @Nullable
    ScheduledTask run(@NotNull final Plugin p0, @NotNull final Consumer<ScheduledTask> p1, @Nullable final Runnable p2);
    
    @Nullable
    ScheduledTask runDelayed(@NotNull final Plugin p0, @NotNull final Consumer<ScheduledTask> p1, @Nullable final Runnable p2, final long p3);
    
    @Nullable
    ScheduledTask runAtFixedRate(@NotNull final Plugin p0, @NotNull final Consumer<ScheduledTask> p1, @Nullable final Runnable p2, final long p3, final long p4);
}
