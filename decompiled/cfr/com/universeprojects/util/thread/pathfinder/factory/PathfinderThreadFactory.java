/*
 * Decompiled with CFR 0.152.
 */
package com.universeprojects.util.thread.pathfinder.factory;

import com.universeprojects.util.thread.pathfinder.PathfinderThread;
import java.util.concurrent.ThreadFactory;
import org.jetbrains.annotations.NotNull;

public class PathfinderThreadFactory
implements ThreadFactory {
    private int threadCount = 1;
    private static transient /* synthetic */ String DkWmgANqod = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public Thread newThread(@NotNull Runnable runnable) {
        return new PathfinderThread(runnable, "universe-path-processor-" + this.threadCount++);
    }
}

