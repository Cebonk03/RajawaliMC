// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.logging.log4j.core.pattern;

import org.apache.logging.log4j.core.impl.ThrowableFormatOptions;

class ThrowableStackTraceRendererFactory
{
    static final ThrowableStackTraceRendererFactory INSTANCE;
    
    ThrowableStackTraceRenderer<?> createStackTraceRenderer(final ThrowableFormatOptions options) {
        return new ThrowableStackTraceRenderer<Object>(options.getIgnorePackages(), options.getLines());
    }
    
    static {
        INSTANCE = new ThrowableStackTraceRendererFactory();
    }
}
