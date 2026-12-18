// 
// Decompiled by Procyon v0.6.0
// 

package com.universeprojects.util.thread.pathfinder.factory;

import com.universeprojects.util.thread.pathfinder.PathfinderThread;
import org.jetbrains.annotations.NotNull;
import java.util.concurrent.ThreadFactory;

public class PathfinderThreadFactory implements ThreadFactory
{
    private int threadCount;
    
    public PathfinderThreadFactory() {
        this.threadCount = 1;
    }
    
    @Override
    public Thread newThread(@NotNull final Runnable runnable) {
        return new PathfinderThread(runnable, "universe-path-processor-" + this.threadCount++);
    }
}
