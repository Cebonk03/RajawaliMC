// 
// Decompiled by Procyon v0.6.0
// 

package net.minecrell.terminalconsole.util;

import org.apache.logging.log4j.core.config.plugins.PluginFactory;
import org.apache.logging.log4j.core.config.plugins.PluginConfiguration;
import org.apache.logging.log4j.core.config.plugins.PluginElement;
import org.apache.logging.log4j.core.config.plugins.PluginAttribute;
import org.apache.logging.log4j.core.config.plugins.validation.constraints.Required;
import org.apache.logging.log4j.core.LogEvent;
import org.apache.logging.log4j.core.pattern.PatternParser;
import org.apache.logging.log4j.core.layout.PatternLayout;
import java.util.ArrayList;
import org.apache.logging.log4j.core.config.Configuration;
import org.apache.logging.log4j.core.layout.PatternMatch;
import java.util.List;
import org.apache.logging.log4j.core.pattern.PatternFormatter;
import org.apache.logging.log4j.util.PerformanceSensitive;
import org.apache.logging.log4j.core.config.plugins.Plugin;
import org.apache.logging.log4j.core.layout.PatternSelector;

@Plugin(name = "LoggerNamePatternSelector", category = "Core", elementType = "patternSelector")
@PerformanceSensitive({ "allocation" })
public final class LoggerNamePatternSelector implements PatternSelector
{
    private final PatternFormatter[] defaultFormatters;
    private final List<LoggerNameSelector> formatters;
    
    protected LoggerNamePatternSelector(final String defaultPattern, final PatternMatch[] properties, final boolean alwaysWriteExceptions, final boolean disableAnsi, final boolean noConsoleNoAnsi, final Configuration config) {
        this.formatters = new ArrayList<LoggerNameSelector>();
        final PatternParser parser = PatternLayout.createPatternParser(config);
        final PatternFormatter[] emptyFormatters = new PatternFormatter[0];
        this.defaultFormatters = parser.parse(defaultPattern, alwaysWriteExceptions, disableAnsi, noConsoleNoAnsi).toArray(emptyFormatters);
        for (final PatternMatch property : properties) {
            final PatternFormatter[] formatters = parser.parse(property.getPattern(), alwaysWriteExceptions, disableAnsi, noConsoleNoAnsi).toArray(emptyFormatters);
            for (final String name : property.getKey().split(",")) {
                this.formatters.add(new LoggerNameSelector(name, formatters));
            }
        }
    }
    
    @Override
    public PatternFormatter[] getFormatters(final LogEvent event) {
        final String loggerName = event.getLoggerName();
        if (loggerName != null) {
            for (int i = 0; i < this.formatters.size(); ++i) {
                final LoggerNameSelector selector = this.formatters.get(i);
                if (selector.test(loggerName)) {
                    return selector.get();
                }
            }
        }
        return this.defaultFormatters;
    }
    
    @PluginFactory
    public static LoggerNamePatternSelector createSelector(@Required(message = "Default pattern is required") @PluginAttribute("defaultPattern") final String defaultPattern, @PluginElement("PatternMatch") final PatternMatch[] properties, @PluginAttribute(value = "alwaysWriteExceptions", defaultBoolean = true) final boolean alwaysWriteExceptions, @PluginAttribute("disableAnsi") final boolean disableAnsi, @PluginAttribute("noConsoleNoAnsi") final boolean noConsoleNoAnsi, @PluginConfiguration final Configuration config) {
        return new LoggerNamePatternSelector(defaultPattern, properties, alwaysWriteExceptions, disableAnsi, noConsoleNoAnsi, config);
    }
    
    private static class LoggerNameSelector
    {
        private final String name;
        private final boolean isPackage;
        private final PatternFormatter[] formatters;
        
        LoggerNameSelector(final String name, final PatternFormatter[] formatters) {
            this.name = name;
            this.isPackage = name.endsWith(".");
            this.formatters = formatters;
        }
        
        PatternFormatter[] get() {
            return this.formatters;
        }
        
        boolean test(final String s) {
            return this.isPackage ? s.startsWith(this.name) : s.equals(this.name);
        }
    }
}
