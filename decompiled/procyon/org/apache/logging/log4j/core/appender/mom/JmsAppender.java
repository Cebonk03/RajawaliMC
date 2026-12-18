// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.logging.log4j.core.appender.mom;

import org.apache.logging.log4j.Logger;
import java.util.concurrent.TimeUnit;
import org.apache.logging.log4j.core.LogEvent;
import javax.jms.JMSException;
import org.apache.logging.log4j.core.config.Property;
import java.io.Serializable;
import org.apache.logging.log4j.core.Layout;
import org.apache.logging.log4j.core.Filter;
import org.apache.logging.log4j.core.config.plugins.PluginBuilderFactory;
import org.apache.logging.log4j.core.config.plugins.PluginAliases;
import org.apache.logging.log4j.core.config.plugins.Plugin;
import org.apache.logging.log4j.core.appender.AbstractAppender;

@Deprecated
@Plugin(name = "JMS-Javax", category = "Core", elementType = "appender", printObject = true)
@PluginAliases({ "JMS", "JMSQueue", "JMSTopic" })
public class JmsAppender extends AbstractAppender
{
    private volatile JmsManager manager;
    
    @PluginBuilderFactory
    public static JmsAppender.Builder newBuilder() {
        return new JmsAppender.Builder((JmsAppender.JmsAppender$1)null);
    }
    
    protected JmsAppender(final String name, final Filter filter, final Layout<? extends Serializable> layout, final boolean ignoreExceptions, final Property[] properties, final JmsManager manager) throws JMSException {
        super(name, filter, layout, ignoreExceptions, properties);
        this.manager = manager;
    }
    
    @Deprecated
    protected JmsAppender(final String name, final Filter filter, final Layout<? extends Serializable> layout, final boolean ignoreExceptions, final JmsManager manager) throws JMSException {
        super(name, filter, layout, ignoreExceptions, Property.EMPTY_ARRAY);
        this.manager = manager;
    }
    
    @Override
    public void append(final LogEvent event) {
        this.manager.send(event, this.toSerializable(event));
    }
    
    public JmsManager getManager() {
        return this.manager;
    }
    
    @Override
    public boolean stop(final long timeout, final TimeUnit timeUnit) {
        this.setStopping();
        boolean stopped = super.stop(timeout, timeUnit, false);
        stopped &= this.manager.stop(timeout, timeUnit);
        this.setStopped();
        return stopped;
    }
}
