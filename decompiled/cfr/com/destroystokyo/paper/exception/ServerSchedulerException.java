/*
 * Decompiled with CFR 0.152.
 */
package com.destroystokyo.paper.exception;

import com.destroystokyo.paper.exception.ServerPluginException;
import com.google.common.base.Preconditions;
import org.bukkit.scheduler.BukkitTask;

public class ServerSchedulerException
extends ServerPluginException {
    private final BukkitTask task;
    private static transient /* synthetic */ String uPwUVanxkK = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public ServerSchedulerException(String message, Throwable cause, BukkitTask task) {
        super(message, cause, task.getOwner());
        this.task = Preconditions.checkNotNull(task, "task");
    }

    public ServerSchedulerException(Throwable cause, BukkitTask task) {
        super(cause, task.getOwner());
        this.task = Preconditions.checkNotNull(task, "task");
    }

    protected ServerSchedulerException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace, BukkitTask task) {
        super(message, cause, enableSuppression, writableStackTrace, task.getOwner());
        this.task = Preconditions.checkNotNull(task, "task");
    }

    public BukkitTask getTask() {
        return this.task;
    }
}

