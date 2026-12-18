/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.scheduler;

import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;

public interface BukkitTask {
    public int getTaskId();

    @NotNull
    public Plugin getOwner();

    public boolean isSync();

    public boolean isCancelled();

    public void cancel();
}

