// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.logging.log4j.core.pattern;

import org.apache.logging.log4j.core.config.Configuration;
import org.apache.logging.log4j.core.config.plugins.Plugin;
import org.jspecify.annotations.NullMarked;

@NullMarked
@Plugin(name = "RootThrowablePatternConverter", category = "Converter")
@ConverterKeys({ "rEx", "rThrowable", "rException" })
public final class RootThrowablePatternConverter extends ThrowablePatternConverter
{
    private RootThrowablePatternConverter(final Configuration config, final String[] options) {
        super("RootThrowable", "throwable", options, config, (ThrowablePropertyRendererFactory)ThrowableInvertedPropertyRendererFactory.INSTANCE, (ThrowableStackTraceRendererFactory)ThrowableInvertedStackTraceRendererFactory.INSTANCE);
    }
    
    public static RootThrowablePatternConverter newInstance(final Configuration config, final String[] options) {
        return new RootThrowablePatternConverter(config, options);
    }
}
