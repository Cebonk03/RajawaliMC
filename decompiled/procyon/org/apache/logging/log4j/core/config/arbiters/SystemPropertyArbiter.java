// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.logging.log4j.core.config.arbiters;

import org.apache.logging.log4j.core.config.plugins.PluginBuilderFactory;
import org.apache.logging.log4j.core.config.plugins.Plugin;

@Plugin(name = "SystemPropertyArbiter", category = "Core", elementType = "Arbiter", deferChildren = true, printObject = true)
public class SystemPropertyArbiter implements Arbiter
{
    private final String propertyName;
    private final String propertyValue;
    
    private SystemPropertyArbiter(final String propertyName, final String propertyValue) {
        this.propertyName = propertyName;
        this.propertyValue = propertyValue;
    }
    
    @Override
    public boolean isCondition() {
        final String value = System.getProperty(this.propertyName);
        return value != null && (this.propertyValue == null || value.equals(this.propertyValue));
    }
    
    @PluginBuilderFactory
    public static SystemPropertyArbiter.Builder newBuilder() {
        return new SystemPropertyArbiter.Builder();
    }
}
