// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.logging.log4j.core.pattern;

import java.util.Objects;
import org.apache.logging.log4j.core.time.Instant;
import org.apache.logging.log4j.core.time.MutableInstant;
import org.apache.logging.log4j.core.LogEvent;
import java.util.Date;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.Arrays;
import java.util.Locale;
import java.util.TimeZone;
import org.apache.logging.log4j.core.util.internal.instant.InstantNumberFormatter;
import org.apache.logging.log4j.core.util.internal.instant.InstantPatternFormatter;
import org.apache.logging.log4j.core.util.internal.instant.InstantFormatter;
import org.apache.logging.log4j.util.PerformanceSensitive;
import org.jspecify.annotations.NullMarked;
import org.apache.logging.log4j.core.config.plugins.Plugin;

@Plugin(name = "DatePatternConverter", category = "Converter")
@ConverterKeys({ "d", "date" })
@NullMarked
@PerformanceSensitive({ "allocation" })
public final class DatePatternConverter extends LogEventPatternConverter implements ArrayPatternConverter
{
    private static final String CLASS_NAME;
    private static final String DEFAULT_PATTERN = "yyyy-MM-dd HH:mm:ss,SSS";
    private final InstantFormatter formatter;
    
    private DatePatternConverter(final String[] options) {
        super("Date", "date");
        this.formatter = createFormatter(options);
    }
    
    private static InstantFormatter createFormatter(final String[] options) {
        try {
            return createFormatterUnsafely(options);
        }
        catch (final Exception error) {
            logOptionReadFailure(options, error, "failed for options: {}, falling back to the default instance");
            return InstantPatternFormatter.newBuilder().setPattern("yyyy-MM-dd HH:mm:ss,SSS").build();
        }
    }
    
    private static InstantFormatter createFormatterUnsafely(final String[] options) {
        final String pattern = readPattern(options);
        final TimeZone timeZone = readTimeZone(options);
        final Locale locale = readLocale(options);
        if ("UNIX".equals(pattern)) {
            return (InstantFormatter)InstantNumberFormatter.EPOCH_SECONDS_ROUNDED;
        }
        if ("UNIX_MILLIS".equals(pattern)) {
            return (InstantFormatter)InstantNumberFormatter.EPOCH_MILLIS_ROUNDED;
        }
        return InstantPatternFormatter.newBuilder().setPattern(pattern).setTimeZone(timeZone).setLocale(locale).build();
    }
    
    private static String readPattern(final String[] options) {
        return (options != null && options.length > 0 && options[0] != null) ? decodeNamedPattern(options[0]) : "yyyy-MM-dd HH:mm:ss,SSS";
    }
    
    static String decodeNamedPattern(final String pattern) {
        final boolean compat = InstantPatternFormatter.LEGACY_FORMATTERS_ENABLED;
        switch (pattern) {
            case "ABSOLUTE": {
                return "HH:mm:ss,SSS";
            }
            case "ABSOLUTE_MICROS": {
                return "HH:mm:ss," + (compat ? "nnnnnn" : "SSSSSS");
            }
            case "ABSOLUTE_NANOS": {
                return "HH:mm:ss," + (compat ? "nnnnnnnnn" : "SSSSSSSSS");
            }
            case "ABSOLUTE_PERIOD": {
                return "HH:mm:ss.SSS";
            }
            case "COMPACT": {
                return "yyyyMMddHHmmssSSS";
            }
            case "DATE": {
                return "dd MMM yyyy HH:mm:ss,SSS";
            }
            case "DATE_PERIOD": {
                return "dd MMM yyyy HH:mm:ss.SSS";
            }
            case "DEFAULT": {
                return "yyyy-MM-dd HH:mm:ss,SSS";
            }
            case "DEFAULT_MICROS": {
                return "yyyy-MM-dd HH:mm:ss," + (compat ? "nnnnnn" : "SSSSSS");
            }
            case "DEFAULT_NANOS": {
                return "yyyy-MM-dd HH:mm:ss," + (compat ? "nnnnnnnnn" : "SSSSSSSSS");
            }
            case "DEFAULT_PERIOD": {
                return "yyyy-MM-dd HH:mm:ss.SSS";
            }
            case "ISO8601_BASIC": {
                return "yyyyMMdd'T'HHmmss,SSS";
            }
            case "ISO8601_BASIC_PERIOD": {
                return "yyyyMMdd'T'HHmmss.SSS";
            }
            case "ISO8601": {
                return "yyyy-MM-dd'T'HH:mm:ss,SSS";
            }
            case "ISO8601_OFFSET_DATE_TIME_HH": {
                return "yyyy-MM-dd'T'HH:mm:ss,SSS" + (compat ? "X" : "x");
            }
            case "ISO8601_OFFSET_DATE_TIME_HHMM": {
                return "yyyy-MM-dd'T'HH:mm:ss,SSS" + (compat ? "XX" : "xx");
            }
            case "ISO8601_OFFSET_DATE_TIME_HHCMM": {
                return "yyyy-MM-dd'T'HH:mm:ss,SSS" + (compat ? "XXX" : "xxx");
            }
            case "ISO8601_PERIOD": {
                return "yyyy-MM-dd'T'HH:mm:ss.SSS";
            }
            case "ISO8601_PERIOD_MICROS": {
                return "yyyy-MM-dd'T'HH:mm:ss." + (compat ? "nnnnnn" : "SSSSSS");
            }
            case "US_MONTH_DAY_YEAR2_TIME": {
                return "dd/MM/yy HH:mm:ss.SSS";
            }
            case "US_MONTH_DAY_YEAR4_TIME": {
                return "dd/MM/yyyy HH:mm:ss.SSS";
            }
            default: {
                return pattern;
            }
        }
    }
    
    private static TimeZone readTimeZone(final String[] options) {
        try {
            if (options != null && options.length > 1 && options[1] != null) {
                return TimeZone.getTimeZone(options[1]);
            }
        }
        catch (final Exception error) {
            logOptionReadFailure(options, error, "failed to read the time zone at index 1 of options: {}, falling back to the default time zone");
        }
        return TimeZone.getDefault();
    }
    
    private static Locale readLocale(final String[] options) {
        try {
            if (options != null && options.length > 2 && options[2] != null) {
                return Locale.forLanguageTag(options[2]);
            }
        }
        catch (final Exception error) {
            logOptionReadFailure(options, error, "failed to read the locale at index 2 of options: {}, falling back to the default locale");
        }
        return Locale.getDefault();
    }
    
    private static void logOptionReadFailure(final String[] options, final Exception error, final String message) {
        if (DatePatternConverter.LOGGER.isWarnEnabled()) {
            final String quotedOptions = Arrays.stream(options).map(option -> '`' + option + '`').collect((Collector<? super Object, ?, String>)Collectors.joining(", "));
            DatePatternConverter.LOGGER.warn("[{}] " + message, DatePatternConverter.CLASS_NAME, quotedOptions, error);
        }
    }
    
    public static DatePatternConverter newInstance(final String[] options) {
        return new DatePatternConverter(options);
    }
    
    @Deprecated
    public void format(final Date date, final StringBuilder buffer) {
        this.format(date.getTime(), buffer);
    }
    
    @Override
    public void format(final LogEvent event, final StringBuilder output) {
        this.format(event.getInstant(), output);
    }
    
    @Deprecated
    public void format(final long epochMillis, final StringBuilder buffer) {
        final MutableInstant instant = new MutableInstant();
        instant.initFromEpochMilli(epochMillis, 0);
        this.format(instant, buffer);
    }
    
    @Deprecated
    public void format(final Instant instant, final StringBuilder buffer) {
        this.formatter.formatTo(buffer, instant);
    }
    
    @Override
    public void format(final Object object, final StringBuilder buffer) {
        Objects.requireNonNull(buffer, "buffer");
        if (object == null) {
            return;
        }
        if (object instanceof LogEvent) {
            this.format((LogEvent)object, buffer);
        }
        else if (object instanceof Date) {
            this.format((Date)object, buffer);
        }
        else if (object instanceof Instant) {
            this.format((Instant)object, buffer);
        }
        else if (object instanceof Long) {
            this.format((long)object, buffer);
        }
        DatePatternConverter.LOGGER.warn("[{}]: unsupported object type `{}`", DatePatternConverter.CLASS_NAME, object.getClass().getCanonicalName());
    }
    
    @Override
    public void format(final StringBuilder buffer, final Object... objects) {
        Objects.requireNonNull(buffer, "buffer");
        if (objects != null) {
            for (final Object object : objects) {
                if (object instanceof Date) {
                    this.format((Date)object, buffer);
                    break;
                }
            }
        }
    }
    
    public String getPattern() {
        return (this.formatter instanceof InstantPatternFormatter) ? ((InstantPatternFormatter)this.formatter).getPattern() : null;
    }
    
    public TimeZone getTimeZone() {
        return (this.formatter instanceof InstantPatternFormatter) ? ((InstantPatternFormatter)this.formatter).getTimeZone() : null;
    }
    
    static {
        CLASS_NAME = DatePatternConverter.class.getSimpleName();
    }
}
