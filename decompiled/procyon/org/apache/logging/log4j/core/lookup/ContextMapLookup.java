// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.logging.log4j.core.lookup;

import org.apache.logging.log4j.core.LogEvent;
import java.util.Objects;
import org.apache.logging.log4j.core.impl.ContextDataInjectorFactory;
import org.apache.logging.log4j.core.ContextDataInjector;
import org.apache.logging.log4j.core.config.plugins.Plugin;

@Plugin(name = "ctx", category = "Lookup")
public class ContextMapLookup implements StrLookup
{
    private final ContextDataInjector injector;
    
    public ContextMapLookup() {
        this.injector = ContextDataInjectorFactory.createInjector();
    }
    
    @Override
    public String lookup(final String key) {
        return Objects.toString(this.injector.getValue(key), null);
    }
    
    @Override
    public String lookup(final LogEvent event, final String key) {
        return (event == null) ? null : event.getContextData().getValue(key);
    }
}
