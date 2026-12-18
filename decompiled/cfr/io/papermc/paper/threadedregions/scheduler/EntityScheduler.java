/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.threadedregions.scheduler;

import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import java.util.function.Consumer;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface EntityScheduler {
    public boolean execute(@NotNull Plugin var1, @NotNull Runnable var2, @Nullable Runnable var3, long var4);

    @Nullable
    public ScheduledTask run(@NotNull Plugin var1, @NotNull Consumer<ScheduledTask> var2, @Nullable Runnable var3);

    @Nullable
    public ScheduledTask runDelayed(@NotNull Plugin var1, @NotNull Consumer<ScheduledTask> var2, @Nullable Runnable var3, long var4);

    @Nullable
    public ScheduledTask runAtFixedRate(@NotNull Plugin var1, @NotNull Consumer<ScheduledTask> var2, @Nullable Runnable var3, long var4, long var6);
}

