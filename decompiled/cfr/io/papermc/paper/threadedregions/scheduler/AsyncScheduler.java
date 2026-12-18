/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.threadedregions.scheduler;

import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;

public interface AsyncScheduler {
    @NotNull
    public ScheduledTask runNow(@NotNull Plugin var1, @NotNull Consumer<ScheduledTask> var2);

    @NotNull
    public ScheduledTask runDelayed(@NotNull Plugin var1, @NotNull Consumer<ScheduledTask> var2, long var3, @NotNull TimeUnit var5);

    @NotNull
    public ScheduledTask runAtFixedRate(@NotNull Plugin var1, @NotNull Consumer<ScheduledTask> var2, long var3, long var5, @NotNull TimeUnit var7);

    public void cancelTasks(@NotNull Plugin var1);
}

