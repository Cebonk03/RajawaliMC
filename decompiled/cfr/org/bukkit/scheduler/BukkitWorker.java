/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.scheduler;

import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;

public interface BukkitWorker {
    public int getTaskId();

    @NotNull
    public Plugin getOwner();

    @NotNull
    public Thread getThread();
}

