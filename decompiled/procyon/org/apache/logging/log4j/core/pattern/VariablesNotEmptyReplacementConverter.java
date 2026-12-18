// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.logging.log4j.core.pattern;

import java.util.function.Function;
import org.apache.logging.log4j.core.LogEvent;
import org.apache.logging.log4j.core.layout.PatternLayout;
import org.apache.logging.log4j.core.config.Configuration;
import java.util.List;
import org.apache.logging.log4j.util.PerformanceSensitive;
import org.apache.logging.log4j.core.config.plugins.Plugin;

@Plugin(name = "notEmpty", category = "Converter")
@ConverterKeys({ "notEmpty", "varsNotEmpty", "variablesNotEmpty" })
@PerformanceSensitive({ "allocation" })
public final class VariablesNotEmptyReplacementConverter extends LogEventPatternConverter
{
    final List<PatternFormatter> formatters;
    
    private VariablesNotEmptyReplacementConverter(final List<PatternFormatter> formatters) {
        super("notEmpty", "notEmpty");
        this.formatters = formatters;
    }
    
    public static VariablesNotEmptyReplacementConverter newInstance(final Configuration config, final String[] options) {
        if (options.length != 1) {
            VariablesNotEmptyReplacementConverter.LOGGER.error("Incorrect number of options on varsNotEmpty. Expected 1 received " + options.length);
            return null;
        }
        if (options[0] == null) {
            VariablesNotEmptyReplacementConverter.LOGGER.error("No pattern supplied on varsNotEmpty");
            return null;
        }
        final PatternParser parser = PatternLayout.createPatternParser(config);
        final List<PatternFormatter> formatters = parser.parse(options[0]);
        return new VariablesNotEmptyReplacementConverter(formatters);
    }
    
    @Override
    public void format(final LogEvent event, final StringBuilder toAppendTo) {
        final int start = toAppendTo.length();
        boolean allVarsEmpty = true;
        boolean hasVars = false;
        for (int i = 0; i < this.formatters.size(); ++i) {
            final PatternFormatter formatter = this.formatters.get(i);
            final int formatterStart = toAppendTo.length();
            formatter.format(event, toAppendTo);
            final LogEventPatternConverter converter = formatter.getConverter();
            if (converter.isVariable()) {
                hasVars = true;
                allVarsEmpty = (allVarsEmpty && sequenceRegionMatches(toAppendTo, formatterStart, converter.emptyVariableOutput()));
            }
        }
        if (!hasVars || allVarsEmpty) {
            toAppendTo.setLength();
        }
    }
    
    private static boolean sequenceRegionMatches(final CharSequence sequence1, final int sequence1Offset, final CharSequence sequence2) {
        final boolean lengthMatches = sequence1.length() - sequence1Offset == sequence2.length();
        if (!lengthMatches) {
            return false;
        }
        for (int i2 = 0; i2 < sequence2.length(); ++i2) {
            final char c2 = sequence2.charAt(i2);
            final int i3 = i2 + sequence1Offset;
            final char c3 = sequence1.charAt(i3);
            if (c2 != c3) {
                return false;
            }
        }
        return true;
    }
    
    @Override
    public boolean handlesThrowable() {
        return this.formatters.stream().map((Function<? super Object, ?>)PatternFormatter::getConverter).anyMatch(LogEventPatternConverter::handlesThrowable);
    }
}
