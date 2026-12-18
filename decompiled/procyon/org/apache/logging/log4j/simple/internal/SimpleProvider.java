// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.logging.log4j.simple.internal;

import org.apache.logging.log4j.simple.SimpleLoggerContextFactory;
import org.apache.logging.log4j.spi.LoggerContextFactory;
import org.apache.logging.log4j.spi.NoOpThreadContextMap;
import org.apache.logging.log4j.spi.ThreadContextMap;
import org.jspecify.annotations.NullMarked;
import org.apache.logging.log4j.spi.Provider;

@NullMarked
public final class SimpleProvider extends Provider
{
    private final ThreadContextMap threadContextMap;
    
    public SimpleProvider() {
        super(null, "2.6.0");
        this.threadContextMap = (SimpleProvider.Config.INSTANCE.showContextMap ? super.getThreadContextMapInstance() : NoOpThreadContextMap.INSTANCE);
    }
    
    @Override
    public LoggerContextFactory getLoggerContextFactory() {
        return (LoggerContextFactory)SimpleLoggerContextFactory.INSTANCE;
    }
    
    @Override
    public ThreadContextMap getThreadContextMapInstance() {
        return this.threadContextMap;
    }
}
