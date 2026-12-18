// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.logging.log4j.core.impl;

import org.apache.logging.log4j.util.StringMap;
import org.apache.logging.log4j.ThreadContext;
import java.util.Map;
import aQute.bnd.annotation.spi.ServiceProvider;
import org.apache.logging.log4j.core.util.ContextDataProvider;

@ServiceProvider(value = ContextDataProvider.class, resolution = "optional")
public class ThreadContextDataProvider implements ContextDataProvider
{
    @Override
    public Map<String, String> supplyContextData() {
        return ThreadContext.getImmutableContext();
    }
    
    @Override
    public StringMap supplyStringMap() {
        return ThreadContext.getThreadContextMap().getReadOnlyContextData();
    }
}
