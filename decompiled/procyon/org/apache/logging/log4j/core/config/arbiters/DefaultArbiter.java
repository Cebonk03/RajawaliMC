// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.logging.log4j.core.config.arbiters;

import org.apache.logging.log4j.core.config.plugins.PluginBuilderFactory;
import org.apache.logging.log4j.core.config.plugins.Plugin;

@Plugin(name = "DefaultArbiter", category = "Core", elementType = "Arbiter", deferChildren = true, printObject = true)
public class DefaultArbiter implements Arbiter
{
    @Override
    public boolean isCondition() {
        return true;
    }
    
    @PluginBuilderFactory
    public static DefaultArbiter.Builder newBuilder() {
        return new DefaultArbiter.Builder();
    }
}
