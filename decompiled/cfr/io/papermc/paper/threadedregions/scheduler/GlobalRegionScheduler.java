/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.threadedregions.scheduler;

import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import java.util.function.Consumer;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;

public interface GlobalRegionScheduler {
    public void execute(@NotNull Plugin var1, @NotNull Runnable var2);

    @NotNull
    public ScheduledTask run(@NotNull Plugin var1, @NotNull Consumer<ScheduledTask> var2);

    @NotNull
    public ScheduledTask runDelayed(@NotNull Plugin var1, @NotNull Consumer<ScheduledTask> var2, long var3);

    @NotNull
    public ScheduledTask runAtFixedRate(@NotNull Plugin var1, @NotNull Consumer<ScheduledTask> var2, long var3, long var5);

    public void cancelTasks(@NotNull Plugin var1);
}

