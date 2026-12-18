// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.logging.log4j.core.async;

import org.apache.logging.log4j.status.StatusLogger;
import org.apache.logging.log4j.util.LoaderUtil;
import org.apache.logging.log4j.core.config.plugins.PluginBuilderFactory;
import org.apache.logging.log4j.core.util.Assert;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.core.config.plugins.Plugin;

@Plugin(name = "AsyncWaitStrategyFactory", category = "Core", printObject = true)
public class AsyncWaitStrategyFactoryConfig
{
    protected static final Logger LOGGER;
    private final String factoryClassName;
    
    public AsyncWaitStrategyFactoryConfig(final String factoryClassName) {
        this.factoryClassName = Assert.requireNonEmpty(factoryClassName, "factoryClassName");
    }
    
    @PluginBuilderFactory
    public static <B extends AsyncWaitStrategyFactoryConfig.Builder<B>> B newBuilder() {
        return (B)new AsyncWaitStrategyFactoryConfig.Builder().asBuilder();
    }
    
    public AsyncWaitStrategyFactory createWaitStrategyFactory() {
        try {
            return LoaderUtil.newCheckedInstanceOf(this.factoryClassName, AsyncWaitStrategyFactory.class);
        }
        catch (final ClassCastException e) {
            AsyncWaitStrategyFactoryConfig.LOGGER.error("Ignoring factory '{}': it is not assignable to AsyncWaitStrategyFactory", this.factoryClassName);
            return null;
        }
        catch (final ReflectiveOperationException e2) {
            AsyncWaitStrategyFactoryConfig.LOGGER.info("Invalid implementation class name value: error creating AsyncWaitStrategyFactory {}: {}", this.factoryClassName, e2.getMessage(), e2);
            return null;
        }
    }
    
    static {
        LOGGER = StatusLogger.getLogger();
    }
}
