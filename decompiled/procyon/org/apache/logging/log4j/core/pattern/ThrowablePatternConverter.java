// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.logging.log4j.core.pattern;

import java.util.Iterator;
import org.apache.logging.log4j.core.layout.PatternLayout;
import java.util.Objects;
import java.util.Collections;
import java.util.ArrayList;
import org.apache.logging.log4j.core.config.Configuration;
import org.apache.logging.log4j.core.impl.ThrowableFormatOptions;
import org.apache.logging.log4j.core.LogEvent;
import java.util.function.Function;
import java.util.List;
import org.apache.logging.log4j.core.config.plugins.Plugin;
import org.jspecify.annotations.NullMarked;

@NullMarked
@Plugin(name = "ThrowablePatternConverter", category = "Converter")
@ConverterKeys({ "ex", "throwable", "exception" })
public class ThrowablePatternConverter extends LogEventPatternConverter
{
    @Deprecated
    protected final List<PatternFormatter> formatters;
    private final Function<LogEvent, String> effectiveLineSeparatorProvider;
    protected final ThrowableFormatOptions options;
    private final ThrowableRenderer renderer;
    
    @Deprecated
    protected ThrowablePatternConverter(final String name, final String style, final String[] options) {
        this(name, style, options, null, null, null);
    }
    
    @Deprecated
    protected ThrowablePatternConverter(final String name, final String style, final String[] options, final Configuration config) {
        this(name, style, options, config, null, null);
    }
    
    ThrowablePatternConverter(final String name, final String style, final String[] options, final Configuration config, final ThrowablePropertyRendererFactory propertyRendererFactory, final ThrowableStackTraceRendererFactory stackTraceRendererFactory) {
        super(name, style);
        this.options = ThrowableFormatOptions.newInstance(options);
        final List<PatternFormatter> suffixFormatters = new ArrayList<PatternFormatter>();
        this.effectiveLineSeparatorProvider = createEffectiveLineSeparator(this.options.getSeparator(), this.options.getSuffix(), config, suffixFormatters);
        this.formatters = Collections.unmodifiableList((List<? extends PatternFormatter>)suffixFormatters);
        this.renderer = createEffectiveRenderer(options, this.options, propertyRendererFactory, stackTraceRendererFactory);
    }
    
    public static ThrowablePatternConverter newInstance(final Configuration config, final String[] options) {
        return new ThrowablePatternConverter("Throwable", "throwable", options, config, null, null);
    }
    
    @Override
    public void format(final LogEvent event, final StringBuilder buffer) {
        Objects.requireNonNull(event, "event");
        Objects.requireNonNull(buffer, "buffer");
        final Throwable throwable = event.getThrown();
        if (throwable != null) {
            final String lineSeparator = this.effectiveLineSeparatorProvider.apply(event);
            this.renderer.renderThrowable(buffer, throwable, lineSeparator);
        }
    }
    
    @Override
    public boolean handlesThrowable() {
        return true;
    }
    
    public ThrowableFormatOptions getOptions() {
        return this.options;
    }
    
    private static Function<LogEvent, String> createEffectiveLineSeparator(final String separator, final String suffix, final Configuration config, final List<PatternFormatter> suffixFormatters) {
        Objects.requireNonNull(separator, "separator");
        Objects.requireNonNull(suffixFormatters, "suffixFormatters");
        if (suffix != null) {
            final PatternParser parser = PatternLayout.createPatternParser(config);
            final List<PatternFormatter> parsedSuffixFormatters = parser.parse(suffix);
            for (final PatternFormatter suffixFormatter : parsedSuffixFormatters) {
                if (!suffixFormatter.handlesThrowable()) {
                    suffixFormatters.add(suffixFormatter);
                }
            }
            return (Function<LogEvent, String>)(logEvent -> {
                final StringBuilder buffer = new StringBuilder();
                buffer.append(' ');
                suffixFormatters.iterator();
                final Iterator iterator2;
                while (iterator2.hasNext()) {
                    final PatternFormatter suffixFormatter2 = iterator2.next();
                    suffixFormatter2.format(logEvent, buffer);
                }
                final boolean blankSuffix = buffer.length() == 1;
                if (blankSuffix) {
                    return separator;
                }
                else {
                    buffer.append(separator);
                    return buffer.toString();
                }
            });
        }
        return (Function<LogEvent, String>)(logEvent -> separator);
    }
    
    private static ThrowableRenderer createEffectiveRenderer(final String[] rawOptions, final ThrowableFormatOptions options, final ThrowablePropertyRendererFactory propertyRendererFactory, final ThrowableStackTraceRendererFactory stackTraceRendererFactory) {
        final ThrowablePropertyRendererFactory effectivePropertyRendererFactory = (propertyRendererFactory != null) ? propertyRendererFactory : ThrowablePropertyRendererFactory.INSTANCE;
        final ThrowableRenderer propertyRenderer = effectivePropertyRendererFactory.createPropertyRenderer(rawOptions);
        if (propertyRenderer != null) {
            return propertyRenderer;
        }
        final ThrowableStackTraceRendererFactory effectiveStackTraceRendererFactory = (stackTraceRendererFactory != null) ? stackTraceRendererFactory : ThrowableStackTraceRendererFactory.INSTANCE;
        return effectiveStackTraceRendererFactory.createStackTraceRenderer(options);
    }
    
    @Deprecated
    protected String getSuffix(final LogEvent logEvent) {
        Objects.requireNonNull(logEvent, "logEvent");
        final String effectiveLineSeparator = this.effectiveLineSeparatorProvider.apply(logEvent);
        if (this.options.getSeparator().equals(effectiveLineSeparator)) {
            return "";
        }
        return effectiveLineSeparator.substring(1, effectiveLineSeparator.length() - this.options.getSeparator().length());
    }
}
