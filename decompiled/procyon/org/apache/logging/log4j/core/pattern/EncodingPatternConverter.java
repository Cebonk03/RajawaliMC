// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.logging.log4j.core.pattern;

import org.apache.logging.log4j.core.LogEvent;
import org.apache.logging.log4j.core.layout.PatternLayout;
import org.apache.logging.log4j.util.EnglishEnums;
import org.apache.logging.log4j.core.config.Configuration;
import java.util.function.Function;
import java.util.List;
import org.apache.logging.log4j.util.PerformanceSensitive;
import org.apache.logging.log4j.core.config.plugins.Plugin;

@Plugin(name = "encode", category = "Converter")
@ConverterKeys({ "enc", "encode" })
@PerformanceSensitive({ "allocation" })
public final class EncodingPatternConverter extends LogEventPatternConverter
{
    private final List<PatternFormatter> formatters;
    private final EncodingPatternConverter.EscapeFormat escapeFormat;
    
    private EncodingPatternConverter(final List<PatternFormatter> formatters, final EncodingPatternConverter.EscapeFormat escapeFormat) {
        super("encode", "encode");
        this.formatters = formatters;
        this.escapeFormat = escapeFormat;
    }
    
    @Override
    public boolean handlesThrowable() {
        return this.formatters.stream().map((Function<? super Object, ?>)PatternFormatter::getConverter).anyMatch(LogEventPatternConverter::handlesThrowable);
    }
    
    public static EncodingPatternConverter newInstance(final Configuration config, final String[] options) {
        if (options.length > 2 || options.length == 0) {
            EncodingPatternConverter.LOGGER.error("Incorrect number of options on escape. Expected 1 or 2, but received {}", (Object)options.length);
            return null;
        }
        if (options[0] == null) {
            EncodingPatternConverter.LOGGER.error("No pattern supplied on escape");
            return null;
        }
        final EncodingPatternConverter.EscapeFormat escapeFormat = (options.length < 2) ? EncodingPatternConverter.EscapeFormat.HTML : EnglishEnums.valueOf(EncodingPatternConverter.EscapeFormat.class, options[1], EncodingPatternConverter.EscapeFormat.HTML);
        final PatternParser parser = PatternLayout.createPatternParser(config);
        final List<PatternFormatter> formatters = parser.parse(options[0]);
        return new EncodingPatternConverter(formatters, escapeFormat);
    }
    
    @Override
    public void format(final LogEvent event, final StringBuilder toAppendTo) {
        final int start = toAppendTo.length();
        for (int i = 0; i < this.formatters.size(); ++i) {
            this.formatters.get(i).format(event, toAppendTo);
        }
        this.escapeFormat.escape(toAppendTo, start);
    }
}
