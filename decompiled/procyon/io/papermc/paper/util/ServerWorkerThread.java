// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.util;

import net.minecraft.util.Util;
import java.util.concurrent.atomic.AtomicInteger;

public class ServerWorkerThread extends Thread
{
    private static final AtomicInteger threadId;
    
    public ServerWorkerThread(final Runnable target, final String poolName, final int priorityModifier) {
        super(target, "Worker-" + poolName + "-" + ServerWorkerThread.threadId.getAndIncrement());
        this.setPriority(5 + priorityModifier);
        this.setDaemon(true);
        this.setUncaughtExceptionHandler(Util::onThreadException);
    }
    
    static {
        threadId = new AtomicInteger(1);
    }
}
