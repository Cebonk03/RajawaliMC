// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.logging.log4j.core.config.arbiters;

import org.apache.logging.log4j.core.config.plugins.PluginBuilderFactory;
import org.apache.logging.log4j.core.config.plugins.Plugin;

@Plugin(name = "EnvironmentArbiter", category = "Core", elementType = "Arbiter", deferChildren = true, printObject = true)
public class EnvironmentArbiter implements Arbiter
{
    private final String propertyName;
    private final String propertyValue;
    
    private EnvironmentArbiter(final String propertyName, final String propertyValue) {
        this.propertyName = propertyName;
        this.propertyValue = propertyValue;
    }
    
    @Override
    public boolean isCondition() {
        final String value = System.getenv(this.propertyName);
        return value != null && (this.propertyValue == null || value.equals(this.propertyValue));
    }
    
    @PluginBuilderFactory
    public static EnvironmentArbiter.Builder newBuilder() {
        return new EnvironmentArbiter.Builder();
    }
}
