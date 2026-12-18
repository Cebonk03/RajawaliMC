// 
// Decompiled by Procyon v0.6.0
// 

package net.minecrell.terminalconsole;

import org.apache.logging.log4j.util.PropertiesUtil;
import org.apache.logging.log4j.core.pattern.PatternParser;
import org.apache.logging.log4j.core.layout.PatternLayout;
import org.apache.logging.log4j.core.config.Configuration;
import org.apache.logging.log4j.core.LogEvent;
import org.apache.logging.log4j.core.pattern.PatternFormatter;
import java.util.List;
import org.apache.logging.log4j.util.PerformanceSensitive;
import org.apache.logging.log4j.core.pattern.ConverterKeys;
import org.apache.logging.log4j.core.config.plugins.Plugin;
import org.apache.logging.log4j.core.pattern.LogEventPatternConverter;

@Plugin(name = "minecraftFormatting", category = "Converter")
@ConverterKeys({ "minecraftFormatting" })
@Deprecated
@PerformanceSensitive({ "allocation" })
public final class MinecraftFormattingConverter extends LogEventPatternConverter
{
    public static final String KEEP_FORMATTING_PROPERTY = "terminal.keepMinecraftFormatting";
    private static final boolean KEEP_FORMATTING;
    static final String ANSI_RESET = "\u001b[m";
    private static final char COLOR_CHAR = '§';
    private static final String LOOKUP = "0123456789abcdefklmnor";
    private static final String[] ansiCodes;
    private final boolean ansi;
    private final List<PatternFormatter> formatters;
    
    protected MinecraftFormattingConverter(final List<PatternFormatter> formatters, final boolean strip) {
        super("minecraftFormatting", null);
        this.formatters = formatters;
        this.ansi = !strip;
    }
    
    @Override
    public void format(final LogEvent event, final StringBuilder toAppendTo) {
        final int start = toAppendTo.length();
        for (int i = 0, size = this.formatters.size(); i < size; ++i) {
            this.formatters.get(i).format(event, toAppendTo);
        }
        if (MinecraftFormattingConverter.KEEP_FORMATTING || toAppendTo.length() == start) {
            return;
        }
        final String content = toAppendTo.substring();
        format(content, toAppendTo, start, this.ansi && TerminalConsoleAppender.isAnsiSupported());
    }
    
    static void format(final String s, final StringBuilder result, final int start, final boolean ansi) {
        int next = s.indexOf(167);
        final int last = s.length() - 1;
        if (next == -1 || next == last) {
            return;
        }
        result.setLength();
        int pos = next;
        do {
            final int format = "0123456789abcdefklmnor".indexOf(Character.toLowerCase(s.charAt(next + 1)));
            if (format != -1) {
                if (pos != next) {
                    result.append(s, pos, next);
                }
                if (ansi) {
                    result.append(MinecraftFormattingConverter.ansiCodes[format]);
                }
                next += 2;
                pos = next;
            }
            else {
                ++next;
            }
            next = s.indexOf(167, next);
        } while (next != -1 && next < last);
        result.append(s, pos, s.length());
        if (ansi) {
            result.append("\u001b[m");
        }
    }
    
    public static MinecraftFormattingConverter newInstance(final Configuration config, final String[] options) {
        if (options.length < 1 || options.length > 2) {
            MinecraftFormattingConverter.LOGGER.error("Incorrect number of options on minecraftFormatting. Expected at least 1, max 2 received " + options.length);
            return null;
        }
        if (options[0] == null) {
            MinecraftFormattingConverter.LOGGER.error("No pattern supplied on minecraftFormatting");
            return null;
        }
        final PatternParser parser = PatternLayout.createPatternParser(config);
        final List<PatternFormatter> formatters = parser.parse(options[0]);
        final boolean strip = options.length > 1 && "strip".equals(options[1]);
        return new MinecraftFormattingConverter(formatters, strip);
    }
    
    static {
        KEEP_FORMATTING = PropertiesUtil.getProperties().getBooleanProperty("terminal.keepMinecraftFormatting");
        ansiCodes = new String[] { "\u001b[0;30m", "\u001b[0;34m", "\u001b[0;32m", "\u001b[0;36m", "\u001b[0;31m", "\u001b[0;35m", "\u001b[0;33m", "\u001b[0;37m", "\u001b[0;30;1m", "\u001b[0;34;1m", "\u001b[0;32;1m", "\u001b[0;36;1m", "\u001b[0;31;1m", "\u001b[0;35;1m", "\u001b[0;33;1m", "\u001b[0;37;1m", "\u001b[5m", "\u001b[21m", "\u001b[9m", "\u001b[4m", "\u001b[3m", "\u001b[m" };
    }
}
