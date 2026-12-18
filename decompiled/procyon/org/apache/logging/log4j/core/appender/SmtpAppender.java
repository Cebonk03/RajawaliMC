// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.logging.log4j.core.appender;

import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.core.LogEvent;
import org.apache.logging.log4j.core.config.DefaultConfiguration;
import org.apache.logging.log4j.core.util.Integers;
import org.apache.logging.log4j.core.util.Booleans;
import org.apache.logging.log4j.core.config.plugins.PluginElement;
import org.apache.logging.log4j.core.config.plugins.validation.constraints.ValidPort;
import org.apache.logging.log4j.core.config.plugins.validation.constraints.Required;
import org.apache.logging.log4j.core.config.plugins.PluginAttribute;
import org.apache.logging.log4j.core.config.plugins.PluginConfiguration;
import org.apache.logging.log4j.core.config.Configuration;
import org.apache.logging.log4j.core.config.plugins.PluginBuilderFactory;
import org.apache.logging.log4j.core.config.Property;
import java.io.Serializable;
import org.apache.logging.log4j.core.Layout;
import org.apache.logging.log4j.core.Filter;
import org.apache.logging.log4j.core.net.MailManager;
import org.apache.logging.log4j.core.config.plugins.Plugin;

@Plugin(name = "SMTP", category = "Core", elementType = "appender", printObject = true)
public final class SmtpAppender extends AbstractAppender
{
    private static final int DEFAULT_BUFFER_SIZE = 512;
    private final MailManager manager;
    
    private SmtpAppender(final String name, final Filter filter, final Layout<? extends Serializable> layout, final MailManager manager, final boolean ignoreExceptions, final Property[] properties) {
        super(name, filter, layout, ignoreExceptions, properties);
        this.manager = manager;
    }
    
    public MailManager getManager() {
        return this.manager;
    }
    
    @PluginBuilderFactory
    public static SmtpAppender.Builder newBuilder() {
        return new SmtpAppender.Builder();
    }
    
    @Deprecated
    public static SmtpAppender createAppender(@PluginConfiguration final Configuration config, @PluginAttribute("name") @Required final String name, @PluginAttribute("to") final String to, @PluginAttribute("cc") final String cc, @PluginAttribute("bcc") final String bcc, @PluginAttribute("from") final String from, @PluginAttribute("replyTo") final String replyTo, @PluginAttribute("subject") final String subject, @PluginAttribute("smtpProtocol") final String smtpProtocol, @PluginAttribute("smtpHost") final String smtpHost, @PluginAttribute(value = "smtpPort", defaultString = "0") @ValidPort final String smtpPortStr, @PluginAttribute("smtpUsername") final String smtpUsername, @PluginAttribute(value = "smtpPassword", sensitive = true) final String smtpPassword, @PluginAttribute("smtpDebug") final String smtpDebug, @PluginAttribute("bufferSize") final String bufferSizeStr, @PluginElement("Layout") final Layout<? extends Serializable> layout, @PluginElement("Filter") final Filter filter, @PluginAttribute("ignoreExceptions") final String ignore) {
        if (name == null) {
            SmtpAppender.LOGGER.error("No name provided for SmtpAppender");
            return null;
        }
        return ((SmtpAppender.Builder)((SmtpAppender.Builder)newBuilder().setIgnoreExceptions(Booleans.parseBoolean(ignore, true))).setSmtpPort(AbstractAppender.parseInt(smtpPortStr, 0)).setSmtpDebug(Boolean.parseBoolean(smtpDebug)).setBufferSize((bufferSizeStr == null) ? 512 : Integers.parseInt(bufferSizeStr)).setLayout((Layout)layout).setFilter(filter).setConfiguration((config != null) ? config : new DefaultConfiguration())).build();
    }
    
    @Override
    public boolean isFiltered(final LogEvent event) {
        final boolean filtered = super.isFiltered(event);
        if (filtered) {
            this.manager.add(event);
        }
        return filtered;
    }
    
    @Override
    public void append(final LogEvent event) {
        this.manager.sendEvents((Layout)this.getLayout(), event);
    }
}
