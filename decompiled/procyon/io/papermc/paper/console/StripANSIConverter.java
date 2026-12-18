// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.console;

import org.apache.logging.log4j.core.pattern.PatternParser;
import org.apache.logging.log4j.core.layout.PatternLayout;
import org.apache.logging.log4j.core.config.Configuration;
import java.util.Iterator;
import org.apache.logging.log4j.core.LogEvent;
import org.apache.logging.log4j.core.pattern.PatternFormatter;
import java.util.List;
import java.util.regex.Pattern;
import org.apache.logging.log4j.core.pattern.ConverterKeys;
import org.apache.logging.log4j.core.config.plugins.Plugin;
import org.apache.logging.log4j.core.pattern.LogEventPatternConverter;

@Plugin(name = "stripAnsi", category = "Converter")
@ConverterKeys({ "stripAnsi" })
public final class StripANSIConverter extends LogEventPatternConverter
{
    private final Pattern ANSI_PATTERN;
    private final List<PatternFormatter> formatters;
    
    private StripANSIConverter(final List<PatternFormatter> formatters) {
        super("stripAnsi", null);
        this.ANSI_PATTERN = Pattern.compile("\\e\\[[\\d;]*[^\\d;]");
        this.formatters = formatters;
    }
    
    @Override
    public void format(final LogEvent event, final StringBuilder toAppendTo) {
        final int start = toAppendTo.length();
        for (final PatternFormatter formatter : this.formatters) {
            formatter.format(event, toAppendTo);
        }
        String content = toAppendTo.substring();
        content = this.ANSI_PATTERN.matcher(content).replaceAll("");
        toAppendTo.setLength();
        toAppendTo.append(content);
    }
    
    public static StripANSIConverter newInstance(final Configuration config, final String[] options) {
        if (options.length != 1) {
            StripANSIConverter.LOGGER.error("Incorrect number of options on stripAnsi. Expected exactly 1, received " + options.length);
            return null;
        }
        final PatternParser parser = PatternLayout.createPatternParser(config);
        final List<PatternFormatter> formatters = parser.parse(options[0]);
        return new StripANSIConverter(formatters);
    }
}
