// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.logging.log4j.core.appender;

import java.util.concurrent.TimeUnit;
import org.apache.logging.log4j.core.LogEvent;
import java.util.Objects;
import org.apache.logging.log4j.core.config.Property;
import org.apache.logging.log4j.core.Filter;
import java.io.Serializable;
import org.apache.logging.log4j.core.Layout;
import org.apache.logging.log4j.core.config.plugins.PluginBuilderFactory;
import org.apache.logging.log4j.status.StatusLogger;
import org.apache.logging.log4j.core.config.plugins.Plugin;

@Plugin(name = "Http", category = "Core", elementType = "appender", printObject = true)
public final class HttpAppender extends AbstractAppender
{
    private static final StatusLogger LOGGER;
    private final HttpManager manager;
    
    @PluginBuilderFactory
    public static <B extends HttpAppender.Builder<B>> B newBuilder() {
        return (B)new HttpAppender.Builder().asBuilder();
    }
    
    private HttpAppender(final String name, final Layout<? extends Serializable> layout, final Filter filter, final boolean ignoreExceptions, final HttpManager manager, final Property[] properties) {
        super(name, filter, layout, ignoreExceptions, properties);
        Objects.requireNonNull(layout, "layout");
        this.manager = Objects.requireNonNull(manager, "manager");
    }
    
    @Override
    public void start() {
        super.start();
        this.manager.startup();
    }
    
    @Override
    public void append(final LogEvent event) {
        try {
            this.manager.send((Layout)this.getLayout(), event);
        }
        catch (final Exception e) {
            this.error("Unable to send HTTP in appender [" + this.getName() + "]", event, e);
        }
    }
    
    @Override
    public boolean stop(final long timeout, final TimeUnit timeUnit) {
        this.setStopping();
        boolean stopped = super.stop(timeout, timeUnit, false);
        stopped &= this.manager.stop(timeout, timeUnit);
        this.setStopped();
        return stopped;
    }
    
    @Override
    public String toString() {
        return "HttpAppender{name=" + this.getName() + ", state=" + this.getState() + '}';
    }
    
    static {
        LOGGER = StatusLogger.getLogger();
    }
}
