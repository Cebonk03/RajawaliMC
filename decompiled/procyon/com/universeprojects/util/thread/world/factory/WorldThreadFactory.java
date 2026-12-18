// 
// Decompiled by Procyon v0.6.0
// 

package com.universeprojects.util.thread.world.factory;

import com.universeprojects.util.thread.world.WorldThread;
import org.jetbrains.annotations.NotNull;
import java.util.concurrent.ThreadFactory;

public final class WorldThreadFactory implements ThreadFactory
{
    private final String worldName;
    
    public WorldThreadFactory(final String worldName) {
        this.worldName = worldName;
    }
    
    @Override
    public Thread newThread(@NotNull final Runnable runnable) {
        final WorldThread thread = new WorldThread(runnable, "universe-" + this.worldName + "-ticker");
        if (thread.isDaemon()) {
            thread.setDaemon(false);
        }
        if (thread.getPriority() != 5) {
            thread.setPriority(5);
        }
        return thread;
    }
}
