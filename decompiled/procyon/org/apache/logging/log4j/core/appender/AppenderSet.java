// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.logging.log4j.core.appender;

import org.apache.logging.log4j.core.LogEvent;
import org.apache.logging.log4j.core.Appender;
import org.apache.logging.log4j.core.config.plugins.PluginBuilderFactory;
import org.apache.logging.log4j.core.config.Node;
import java.util.Map;
import org.apache.logging.log4j.core.config.Configuration;
import org.apache.logging.log4j.status.StatusLogger;
import org.apache.logging.log4j.core.config.plugins.Plugin;

@Plugin(name = "AppenderSet", category = "Core", printObject = true, deferChildren = true)
public class AppenderSet
{
    private static final StatusLogger LOGGER;
    private final Configuration configuration;
    private final Map<String, Node> nodeMap;
    
    @PluginBuilderFactory
    public static AppenderSet.Builder newBuilder() {
        return new AppenderSet.Builder();
    }
    
    private AppenderSet(final Configuration configuration, final Map<String, Node> appenders) {
        this.configuration = configuration;
        this.nodeMap = appenders;
    }
    
    public Appender createAppender(final String actualAppenderName, final String sourceAppenderName) {
        final Node node = this.nodeMap.get(actualAppenderName);
        if (node == null) {
            AppenderSet.LOGGER.error("No node named {} in {}", actualAppenderName, this);
            return null;
        }
        node.getAttributes().put("name", sourceAppenderName);
        if (!node.getType().getElementName().equals("appender")) {
            AppenderSet.LOGGER.error("No Appender was configured for name {} " + actualAppenderName);
            return null;
        }
        final Node appNode = new Node(node);
        this.configuration.createConfiguration(appNode, null);
        if (appNode.getObject() instanceof Appender) {
            final Appender app = appNode.getObject();
            app.start();
            return app;
        }
        AppenderSet.LOGGER.error("Unable to create Appender of type " + node.getName());
        return null;
    }
    
    static {
        LOGGER = StatusLogger.getLogger();
    }
}
