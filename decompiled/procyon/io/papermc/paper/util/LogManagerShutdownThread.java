// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.util;

import org.apache.logging.log4j.LogManager;

public final class LogManagerShutdownThread extends Thread
{
    static LogManagerShutdownThread INSTANCE;
    
    public static void hook() {
        if (LogManagerShutdownThread.INSTANCE == null) {
            throw new IllegalStateException("Cannot re-hook after being unhooked");
        }
        Runtime.getRuntime().addShutdownHook(LogManagerShutdownThread.INSTANCE);
    }
    
    public static void unhook() {
        Runtime.getRuntime().removeShutdownHook(LogManagerShutdownThread.INSTANCE);
        LogManagerShutdownThread.INSTANCE = null;
    }
    
    private LogManagerShutdownThread() {
        super("Log4j2 Shutdown Thread");
    }
    
    @Override
    public void run() {
        LogManager.shutdown();
    }
    
    static {
        LogManagerShutdownThread.INSTANCE = new LogManagerShutdownThread();
    }
}
