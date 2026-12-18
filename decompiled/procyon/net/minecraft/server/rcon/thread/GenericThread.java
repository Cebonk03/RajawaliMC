// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.rcon.thread;

import com.mojang.logging.LogUtils;
import net.minecraft.DefaultUncaughtExceptionHandlerWithName;
import java.util.concurrent.atomic.AtomicInteger;
import org.slf4j.Logger;

public abstract class GenericThread implements Runnable
{
    private static final Logger LOGGER;
    private static final AtomicInteger UNIQUE_THREAD_ID;
    private static final int MAX_STOP_WAIT = 5;
    protected volatile boolean running;
    protected final String name;
    protected Thread thread;
    
    protected GenericThread(final String name) {
        this.name = name;
    }
    
    public synchronized boolean start() {
        if (this.running) {
            return true;
        }
        this.running = true;
        (this.thread = new Thread((Runnable)this, this.name + " #" + GenericThread.UNIQUE_THREAD_ID.incrementAndGet())).setUncaughtExceptionHandler(new DefaultUncaughtExceptionHandlerWithName(GenericThread.LOGGER));
        this.thread.start();
        GenericThread.LOGGER.info("Thread {} started", this.name);
        return true;
    }
    
    public synchronized void stop() {
        this.running = false;
        if (null != this.thread) {
            int i = 0;
            while (this.thread.isAlive()) {
                try {
                    this.thread.join(1000L);
                    if (++i >= 5) {
                        GenericThread.LOGGER.warn("Waited {} seconds attempting force stop!", (Object)i);
                    }
                    else {
                        if (!this.thread.isAlive()) {
                            continue;
                        }
                        GenericThread.LOGGER.warn("Thread {} ({}) failed to exit after {} second(s)", this, this.thread.getState(), i, new Exception("Stack:"));
                        this.thread.interrupt();
                    }
                }
                catch (final InterruptedException ex) {}
            }
            GenericThread.LOGGER.info("Thread {} stopped", this.name);
            this.thread = null;
        }
    }
    
    public boolean isRunning() {
        return this.running;
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        UNIQUE_THREAD_ID = new AtomicInteger(0);
    }
}
