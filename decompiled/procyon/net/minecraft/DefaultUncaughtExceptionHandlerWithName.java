// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft;

import org.slf4j.Logger;

public class DefaultUncaughtExceptionHandlerWithName implements Thread.UncaughtExceptionHandler
{
    private final Logger logger;
    
    public DefaultUncaughtExceptionHandlerWithName(final Logger logger) {
        this.logger = logger;
    }
    
    @Override
    public void uncaughtException(final Thread thread, final Throwable exception) {
        this.logger.error("Caught previously unhandled exception :");
        this.logger.error(thread.getName(), exception);
    }
}
