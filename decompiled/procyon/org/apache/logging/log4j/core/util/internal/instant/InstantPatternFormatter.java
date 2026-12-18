// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.logging.log4j.core.util.internal.instant;

import org.apache.logging.log4j.util.Strings;
import java.util.Objects;
import org.apache.logging.log4j.core.util.Constants;
import org.apache.logging.log4j.util.PropertiesUtil;
import java.util.TimeZone;
import java.util.Locale;

public interface InstantPatternFormatter extends InstantFormatter
{
    public static final boolean LEGACY_FORMATTERS_ENABLED = "legacy".equalsIgnoreCase(PropertiesUtil.getProperties().getStringProperty("log4j2.instantFormatter"));
    
    String getPattern();
    
    Locale getLocale();
    
    TimeZone getTimeZone();
    
    default Builder newBuilder() {
        return new Builder();
    }
    
    public static final class Builder
    {
        private String pattern;
        private Locale locale;
        private TimeZone timeZone;
        private boolean cachingEnabled;
        private boolean legacyFormattersEnabled;
        
        private Builder() {
            this.locale = Locale.getDefault();
            this.timeZone = TimeZone.getDefault();
            this.cachingEnabled = Constants.ENABLE_THREADLOCALS;
            this.legacyFormattersEnabled = InstantPatternFormatter.LEGACY_FORMATTERS_ENABLED;
        }
        
        public String getPattern() {
            return this.pattern;
        }
        
        public Builder setPattern(final String pattern) {
            this.pattern = pattern;
            return this;
        }
        
        public Locale getLocale() {
            return this.locale;
        }
        
        public Builder setLocale(final Locale locale) {
            this.locale = locale;
            return this;
        }
        
        public TimeZone getTimeZone() {
            return this.timeZone;
        }
        
        public Builder setTimeZone(final TimeZone timeZone) {
            this.timeZone = timeZone;
            return this;
        }
        
        public boolean isCachingEnabled() {
            return this.cachingEnabled;
        }
        
        public Builder setCachingEnabled(final boolean cachingEnabled) {
            this.cachingEnabled = cachingEnabled;
            return this;
        }
        
        public boolean isLegacyFormattersEnabled() {
            return this.legacyFormattersEnabled;
        }
        
        public Builder setLegacyFormattersEnabled(final boolean legacyFormattersEnabled) {
            this.legacyFormattersEnabled = legacyFormattersEnabled;
            return this;
        }
        
        public InstantPatternFormatter build() {
            Objects.requireNonNull(this.locale, "locale");
            Objects.requireNonNull(this.timeZone, "timeZone");
            if (Strings.isBlank(this.pattern)) {
                return createLiteralFormatter(this.pattern, this.locale, this.timeZone);
            }
            if (this.legacyFormattersEnabled) {
                return (InstantPatternFormatter)new InstantPatternLegacyFormatter(this.pattern, this.locale, this.timeZone);
            }
            final InstantPatternDynamicFormatter formatter = new InstantPatternDynamicFormatter(this.pattern, this.locale, this.timeZone);
            if (!this.cachingEnabled) {
                return formatter;
            }
            switch (formatter.getPrecision()) {
                case NANOS:
                case MICROS: {
                    return formatter;
                }
                case MILLIS: {
                    return InstantPatternThreadLocalCachedFormatter.ofMilliPrecision(formatter);
                }
                default: {
                    return InstantPatternThreadLocalCachedFormatter.ofSecondPrecision(formatter);
                }
            }
        }
        
        private static InstantPatternFormatter createLiteralFormatter(final String literal, final Locale locale, final TimeZone timeZone) {
            return (InstantPatternFormatter)new Builder.InstantPatternFormatter$Builder$1(literal, locale, timeZone);
        }
    }
}
