// 
// Decompiled by Procyon v0.6.0
// 

package net.minecrell.terminalconsole;

import org.apache.logging.log4j.core.pattern.PatternParser;
import org.apache.logging.log4j.core.layout.PatternLayout;
import org.apache.logging.log4j.core.config.Configuration;
import java.util.Iterator;
import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.core.LogEvent;
import org.apache.logging.log4j.core.pattern.PatternFormatter;
import java.util.List;
import org.apache.logging.log4j.util.PerformanceSensitive;
import org.apache.logging.log4j.core.pattern.ConverterKeys;
import org.apache.logging.log4j.core.config.plugins.Plugin;
import org.apache.logging.log4j.core.pattern.LogEventPatternConverter;

@Plugin(name = "highlightError", category = "Converter")
@ConverterKeys({ "highlightError" })
@PerformanceSensitive({ "allocation" })
public final class HighlightErrorConverter extends LogEventPatternConverter
{
    private static final String ANSI_RESET = "\u001b[m";
    private static final String ANSI_ERROR = "\u001b[31;1m";
    private static final String ANSI_WARN = "\u001b[33;1m";
    private final List<PatternFormatter> formatters;
    
    protected HighlightErrorConverter(final List<PatternFormatter> formatters) {
        super("highlightError", null);
        this.formatters = formatters;
    }
    
    @Override
    public void format(final LogEvent event, final StringBuilder toAppendTo) {
        if (TerminalConsoleAppender.isAnsiSupported()) {
            final Level level = event.getLevel();
            if (level.isMoreSpecificThan(Level.ERROR)) {
                this.format("\u001b[31;1m", event, toAppendTo);
                return;
            }
            if (level.isMoreSpecificThan(Level.WARN)) {
                this.format("\u001b[33;1m", event, toAppendTo);
                return;
            }
        }
        for (int i = 0, size = this.formatters.size(); i < size; ++i) {
            this.formatters.get(i).format(event, toAppendTo);
        }
    }
    
    private void format(final String style, final LogEvent event, final StringBuilder toAppendTo) {
        final int start = toAppendTo.length();
        toAppendTo.append(style);
        final int end = toAppendTo.length();
        for (int i = 0, size = this.formatters.size(); i < size; ++i) {
            this.formatters.get(i).format(event, toAppendTo);
        }
        if (toAppendTo.length() == end) {
            toAppendTo.setLength();
        }
        else {
            toAppendTo.append("\u001b[m");
        }
    }
    
    @Override
    public boolean handlesThrowable() {
        for (final PatternFormatter formatter : this.formatters) {
            if (formatter.handlesThrowable()) {
                return true;
            }
        }
        return false;
    }
    
    public static HighlightErrorConverter newInstance(final Configuration config, final String[] options) {
        if (options.length != 1) {
            HighlightErrorConverter.LOGGER.error("Incorrect number of options on highlightError. Expected 1 received " + options.length);
            return null;
        }
        if (options[0] == null) {
            HighlightErrorConverter.LOGGER.error("No pattern supplied on highlightError");
            return null;
        }
        final PatternParser parser = PatternLayout.createPatternParser(config);
        final List<PatternFormatter> formatters = parser.parse(options[0]);
        return new HighlightErrorConverter(formatters);
    }
}
