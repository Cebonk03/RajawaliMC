// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.logging.log4j.core.appender;

import org.apache.logging.log4j.core.config.plugins.PluginBuilderFactory;
import org.apache.logging.log4j.core.util.CloseShieldOutputStream;
import org.apache.logging.log4j.core.util.NullOutputStream;
import org.apache.logging.log4j.core.config.plugins.PluginFactory;
import org.apache.logging.log4j.core.config.Property;
import org.apache.logging.log4j.core.layout.PatternLayout;
import java.io.OutputStream;
import org.apache.logging.log4j.core.Filter;
import java.io.Serializable;
import org.apache.logging.log4j.core.Layout;
import org.apache.logging.log4j.core.config.plugins.Plugin;

@Plugin(name = "OutputStream", category = "Core", elementType = "appender", printObject = true)
public final class OutputStreamAppender extends AbstractOutputStreamAppender<OutputStreamManager>
{
    private static OutputStreamAppender.OutputStreamManagerFactory factory;
    
    @PluginFactory
    public static OutputStreamAppender createAppender(Layout<? extends Serializable> layout, final Filter filter, final OutputStream target, final String name, final boolean follow, final boolean ignore) {
        if (name == null) {
            OutputStreamAppender.LOGGER.error("No name provided for OutputStreamAppender");
            return null;
        }
        if (layout == null) {
            layout = PatternLayout.createDefaultLayout();
        }
        return new OutputStreamAppender(name, layout, filter, getManager(target, follow, layout), ignore, null);
    }
    
    private static OutputStreamManager getManager(final OutputStream target, final boolean follow, final Layout<? extends Serializable> layout) {
        final OutputStream os = (target == null) ? NullOutputStream.getInstance() : new CloseShieldOutputStream(target);
        final OutputStream targetRef = (target == null) ? os : target;
        final String managerName = targetRef.getClass().getName() + "@" + Integer.toHexString(targetRef.hashCode()) + '.' + follow;
        return OutputStreamManager.getManager(managerName, new OutputStreamAppender.FactoryData(os, managerName, (Layout)layout), (ManagerFactory<? extends OutputStreamManager, OutputStreamAppender.FactoryData>)OutputStreamAppender.factory);
    }
    
    @PluginBuilderFactory
    public static <B extends OutputStreamAppender.Builder<B>> B newBuilder() {
        return (B)new OutputStreamAppender.Builder().asBuilder();
    }
    
    private OutputStreamAppender(final String name, final Layout<? extends Serializable> layout, final Filter filter, final OutputStreamManager manager, final boolean ignoreExceptions, final Property[] properties) {
        super(name, layout, filter, ignoreExceptions, true, properties, manager);
    }
    
    static {
        OutputStreamAppender.factory = new OutputStreamAppender.OutputStreamManagerFactory((OutputStreamAppender.OutputStreamAppender$1)null);
    }
}
