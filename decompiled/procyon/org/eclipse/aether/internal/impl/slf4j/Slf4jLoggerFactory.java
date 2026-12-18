// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.internal.impl.slf4j;

import org.slf4j.spi.LocationAwareLogger;
import org.eclipse.aether.spi.log.Logger;
import org.eclipse.aether.spi.locator.ServiceLocator;
import javax.inject.Inject;
import org.eclipse.sisu.Nullable;
import org.slf4j.ILoggerFactory;
import javax.inject.Named;
import javax.inject.Singleton;
import org.eclipse.aether.spi.locator.Service;
import org.eclipse.aether.spi.log.LoggerFactory;

@Singleton
@Named("slf4j")
@Deprecated
public class Slf4jLoggerFactory implements LoggerFactory, Service
{
    private static final boolean AVAILABLE;
    private ILoggerFactory factory;
    
    public static boolean isSlf4jAvailable() {
        return Slf4jLoggerFactory.AVAILABLE;
    }
    
    public Slf4jLoggerFactory() {
    }
    
    @Inject
    Slf4jLoggerFactory(@Nullable final ILoggerFactory factory) {
        this.setLoggerFactory(factory);
    }
    
    @Override
    public void initService(final ServiceLocator locator) {
        this.setLoggerFactory(locator.getService(ILoggerFactory.class));
    }
    
    public Slf4jLoggerFactory setLoggerFactory(final ILoggerFactory factory) {
        this.factory = factory;
        return this;
    }
    
    @Override
    public Logger getLogger(final String name) {
        final org.slf4j.Logger logger = this.getFactory().getLogger(name);
        if (logger instanceof LocationAwareLogger) {
            return (Logger)new Slf4jLoggerFactory.Slf4jLoggerEx((LocationAwareLogger)logger);
        }
        return (Logger)new Slf4jLoggerFactory.Slf4jLogger(logger);
    }
    
    private ILoggerFactory getFactory() {
        if (this.factory == null) {
            this.factory = org.slf4j.LoggerFactory.getILoggerFactory();
        }
        return this.factory;
    }
    
    static {
        boolean available;
        try {
            Slf4jLoggerFactory.class.getClassLoader().loadClass("org.slf4j.ILoggerFactory");
            available = true;
        }
        catch (final Exception | LinkageError e) {
            available = false;
        }
        AVAILABLE = available;
    }
}
