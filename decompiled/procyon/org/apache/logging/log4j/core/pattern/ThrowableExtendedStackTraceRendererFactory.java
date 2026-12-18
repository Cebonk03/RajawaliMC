// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.logging.log4j.core.pattern;

import org.apache.logging.log4j.core.impl.ThrowableFormatOptions;

final class ThrowableExtendedStackTraceRendererFactory extends ThrowableStackTraceRendererFactory
{
    static final ThrowableExtendedStackTraceRendererFactory INSTANCE;
    
    private ThrowableExtendedStackTraceRendererFactory() {
    }
    
    @Override
    ThrowableExtendedStackTraceRenderer createStackTraceRenderer(final ThrowableFormatOptions options) {
        return new ThrowableExtendedStackTraceRenderer(options.getIgnorePackages(), options.getLines());
    }
    
    static {
        INSTANCE = new ThrowableExtendedStackTraceRendererFactory();
    }
}
