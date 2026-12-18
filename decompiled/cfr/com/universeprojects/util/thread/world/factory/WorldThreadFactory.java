/*
 * Decompiled with CFR 0.152.
 */
package com.universeprojects.util.thread.world.factory;

import com.universeprojects.util.thread.world.WorldThread;
import java.util.concurrent.ThreadFactory;
import org.jetbrains.annotations.NotNull;

public final class WorldThreadFactory
implements ThreadFactory {
    private final String worldName;
    private static transient /* synthetic */ String NBigDVbLcc = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public WorldThreadFactory(String worldName) {
        this.worldName = worldName;
    }

    @Override
    public Thread newThread(@NotNull Runnable runnable) {
        WorldThread thread = new WorldThread(runnable, "universe-" + this.worldName + "-ticker");
        if (thread.isDaemon()) {
            thread.setDaemon(false);
        }
        if (thread.getPriority() != 5) {
            thread.setPriority(5);
        }
        return thread;
    }
}

