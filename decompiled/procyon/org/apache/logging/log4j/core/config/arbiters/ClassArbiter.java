// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.logging.log4j.core.config.arbiters;

import org.apache.logging.log4j.core.config.plugins.PluginBuilderFactory;
import org.apache.logging.log4j.util.LoaderUtil;
import org.apache.logging.log4j.core.config.plugins.Plugin;

@Plugin(name = "ClassArbiter", category = "Core", elementType = "Arbiter", printObject = true, deferChildren = true)
public class ClassArbiter implements Arbiter
{
    private final String className;
    
    private ClassArbiter(final String className) {
        this.className = className;
    }
    
    @Override
    public boolean isCondition() {
        return LoaderUtil.isClassAvailable(this.className);
    }
    
    @PluginBuilderFactory
    public static ClassArbiter.Builder newBuilder() {
        return new ClassArbiter.Builder();
    }
}
