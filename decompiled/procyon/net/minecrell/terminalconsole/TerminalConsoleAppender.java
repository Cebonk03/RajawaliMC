// 
// Decompiled by Procyon v0.6.0
// 

package net.minecrell.terminalconsole;

import org.apache.logging.log4j.util.PropertiesUtil;
import org.apache.logging.log4j.core.config.plugins.PluginFactory;
import org.apache.logging.log4j.core.layout.PatternLayout;
import org.apache.logging.log4j.core.config.plugins.PluginElement;
import org.apache.logging.log4j.core.config.plugins.PluginAttribute;
import org.apache.logging.log4j.core.config.plugins.validation.constraints.Required;
import org.apache.logging.log4j.core.LogEvent;
import java.io.IOException;
import org.jline.terminal.TerminalBuilder;
import java.io.Serializable;
import org.apache.logging.log4j.core.Layout;
import org.apache.logging.log4j.core.Filter;
import org.jline.reader.LineReader;
import org.jline.terminal.Terminal;
import java.io.PrintStream;
import org.apache.logging.log4j.core.config.plugins.Plugin;
import org.apache.logging.log4j.core.appender.AbstractAppender;

@Plugin(name = "TerminalConsole", category = "Core", elementType = "appender", printObject = true)
public final class TerminalConsoleAppender extends AbstractAppender
{
    public static final String PLUGIN_NAME = "TerminalConsole";
    static final String PROPERTY_PREFIX = "terminal";
    public static final String JLINE_OVERRIDE_PROPERTY = "terminal.jline";
    public static final String ANSI_OVERRIDE_PROPERTY = "terminal.ansi";
    private static final Boolean ANSI_OVERRIDE;
    private static final PrintStream stdout;
    private static boolean initialized;
    private static Terminal terminal;
    private static LineReader reader;
    
    public static synchronized Terminal getTerminal() {
        return TerminalConsoleAppender.terminal;
    }
    
    public static synchronized LineReader getReader() {
        return TerminalConsoleAppender.reader;
    }
    
    public static synchronized void setReader(final LineReader newReader) {
        if (newReader != null && newReader.getTerminal() != TerminalConsoleAppender.terminal) {
            throw new IllegalArgumentException("Reader was not created with TerminalConsoleAppender.getTerminal()");
        }
        TerminalConsoleAppender.reader = newReader;
    }
    
    public static boolean isAnsiSupported() {
        if (!TerminalConsoleAppender.initialized) {
            initializeTerminal();
        }
        return (TerminalConsoleAppender.ANSI_OVERRIDE != null) ? TerminalConsoleAppender.ANSI_OVERRIDE : (TerminalConsoleAppender.terminal != null);
    }
    
    protected TerminalConsoleAppender(final String name, final Filter filter, final Layout<? extends Serializable> layout, final boolean ignoreExceptions) {
        super(name, filter, layout, ignoreExceptions);
        if (!TerminalConsoleAppender.initialized) {
            initializeTerminal();
        }
    }
    
    private static synchronized void initializeTerminal() {
        if (!TerminalConsoleAppender.initialized) {
            TerminalConsoleAppender.initialized = true;
            final Boolean jlineOverride = getOptionalBooleanProperty("terminal.jline");
            final boolean dumb = jlineOverride == Boolean.TRUE || System.getProperty("java.class.path").contains("idea_rt.jar");
            if (jlineOverride != Boolean.FALSE) {
                try {
                    TerminalConsoleAppender.terminal = TerminalBuilder.builder().dumb(dumb).build();
                }
                catch (final IllegalStateException e) {
                    if (TerminalConsoleAppender.LOGGER.isDebugEnabled()) {
                        TerminalConsoleAppender.LOGGER.warn("Advanced terminal features are not available in this environment", e);
                    }
                    else {
                        TerminalConsoleAppender.LOGGER.warn("Advanced terminal features are not available in this environment");
                    }
                }
                catch (final IOException e2) {
                    TerminalConsoleAppender.LOGGER.error("Failed to initialize terminal. Falling back to standard console", e2);
                }
            }
        }
    }
    
    @Override
    public void append(final LogEvent event) {
        print(this.getLayout().toSerializable(event).toString());
    }
    
    private static synchronized void print(final String text) {
        if (TerminalConsoleAppender.terminal != null) {
            if (TerminalConsoleAppender.reader != null) {
                TerminalConsoleAppender.reader.printAbove(text);
            }
            else {
                TerminalConsoleAppender.terminal.writer().print(text);
                TerminalConsoleAppender.terminal.writer().flush();
            }
        }
        else {
            TerminalConsoleAppender.stdout.print(text);
        }
    }
    
    public static synchronized void close() throws IOException {
        if (TerminalConsoleAppender.initialized) {
            TerminalConsoleAppender.initialized = false;
            TerminalConsoleAppender.reader = null;
            if (TerminalConsoleAppender.terminal != null) {
                try {
                    TerminalConsoleAppender.terminal.close();
                }
                finally {
                    TerminalConsoleAppender.terminal = null;
                }
            }
        }
    }
    
    @PluginFactory
    public static TerminalConsoleAppender createAppender(@Required(message = "No name provided for TerminalConsoleAppender") @PluginAttribute("name") final String name, @PluginElement("Filter") final Filter filter, @PluginElement("Layout") Layout<? extends Serializable> layout, @PluginAttribute(value = "ignoreExceptions", defaultBoolean = true) final boolean ignoreExceptions) {
        if (layout == null) {
            layout = PatternLayout.createDefaultLayout();
        }
        return new TerminalConsoleAppender(name, filter, layout, ignoreExceptions);
    }
    
    private static Boolean getOptionalBooleanProperty(final String name) {
        final String value = PropertiesUtil.getProperties().getStringProperty(name);
        if (value == null) {
            return null;
        }
        if (value.equalsIgnoreCase("true")) {
            return Boolean.TRUE;
        }
        if (value.equalsIgnoreCase("false")) {
            return Boolean.FALSE;
        }
        TerminalConsoleAppender.LOGGER.warn("Invalid value for boolean input property '{}': {}", name, value);
        return null;
    }
    
    static {
        ANSI_OVERRIDE = getOptionalBooleanProperty("terminal.ansi");
        stdout = System.out;
    }
}
