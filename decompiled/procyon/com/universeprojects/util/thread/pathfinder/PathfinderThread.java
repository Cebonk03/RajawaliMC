// 
// Decompiled by Procyon v0.6.0
// 

package com.universeprojects.util.thread.pathfinder;

import ca.spottedleaf.moonrise.common.util.TickThread;

public class PathfinderThread extends TickThread
{
    public PathfinderThread(final Runnable task, final String threadName) {
        super(task, threadName);
    }
}
