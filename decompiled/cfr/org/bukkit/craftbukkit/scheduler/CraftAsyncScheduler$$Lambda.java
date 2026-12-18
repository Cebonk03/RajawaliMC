/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.scheduler;

import org.bukkit.craftbukkit.scheduler.CraftAsyncScheduler;

final class CraftAsyncScheduler$$Lambda
implements Runnable {
    private final CraftAsyncScheduler arg$1;
    private static transient /* synthetic */ String DzKTXXbsZA = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private CraftAsyncScheduler$$Lambda(CraftAsyncScheduler craftAsyncScheduler) {
        this.arg$1 = craftAsyncScheduler;
    }

    @Override
    public void run() {
        this.arg$1.lambda$mainThreadHeartbeat$2();
    }
}

