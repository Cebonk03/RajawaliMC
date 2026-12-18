// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.logging.log4j.core.appender;

import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.core.config.plugins.PluginBuilderFactory;
import org.apache.logging.log4j.core.util.CloseShieldWriter;
import org.apache.logging.log4j.core.config.plugins.PluginFactory;
import org.apache.logging.log4j.core.config.Property;
import org.apache.logging.log4j.core.layout.PatternLayout;
import java.io.Writer;
import org.apache.logging.log4j.core.Filter;
import org.apache.logging.log4j.core.StringLayout;
import org.apache.logging.log4j.core.config.plugins.Plugin;

@Plugin(name = "Writer", category = "Core", elementType = "appender", printObject = true)
public final class WriterAppender extends AbstractWriterAppender<WriterManager>
{
    private static WriterAppender.WriterManagerFactory factory;
    
    @PluginFactory
    public static WriterAppender createAppender(StringLayout layout, final Filter filter, final Writer target, final String name, final boolean follow, final boolean ignore) {
        if (name == null) {
            WriterAppender.LOGGER.error("No name provided for WriterAppender");
            return null;
        }
        if (layout == null) {
            layout = PatternLayout.createDefaultLayout();
        }
        return new WriterAppender(name, layout, filter, getManager(target, follow, layout), ignore, null);
    }
    
    private static WriterManager getManager(final Writer target, final boolean follow, final StringLayout layout) {
        final Writer writer = (Writer)new CloseShieldWriter(target);
        final String managerName = target.getClass().getName() + "@" + Integer.toHexString(target.hashCode()) + '.' + follow;
        return WriterManager.getManager(managerName, (Object)new WriterAppender.FactoryData(writer, managerName, layout), (ManagerFactory)WriterAppender.factory);
    }
    
    @PluginBuilderFactory
    public static <B extends WriterAppender.Builder<B>> B newBuilder() {
        return (B)new WriterAppender.Builder().asBuilder();
    }
    
    private WriterAppender(final String name, final StringLayout layout, final Filter filter, final WriterManager manager, final boolean ignoreExceptions, final Property[] properties) {
        super(name, layout, filter, ignoreExceptions, true, properties, manager);
    }
    
    static {
        WriterAppender.factory = new WriterAppender.WriterManagerFactory((WriterAppender.WriterAppender$1)null);
    }
}
