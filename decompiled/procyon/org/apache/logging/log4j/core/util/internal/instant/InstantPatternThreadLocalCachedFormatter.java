// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.logging.log4j.core.util.internal.instant;

import java.util.TimeZone;
import java.util.Locale;
import java.util.Objects;
import java.util.function.Supplier;
import java.time.temporal.ChronoUnit;
import org.apache.logging.log4j.core.time.Instant;
import java.util.function.Function;

final class InstantPatternThreadLocalCachedFormatter implements InstantPatternFormatter
{
    private final InstantPatternFormatter formatter;
    private final Function<Instant, Long> epochInstantExtractor;
    private final ThreadLocal<Object[]> epochInstantAndBufferRef;
    private final ChronoUnit precision;
    
    private static Object[] createEpochInstantAndBuffer() {
        return new Object[] { -1L, new StringBuilder() };
    }
    
    private InstantPatternThreadLocalCachedFormatter(final InstantPatternFormatter formatter, final Function<Instant, Long> epochInstantExtractor, final ChronoUnit precision) {
        this.epochInstantAndBufferRef = ThreadLocal.withInitial((Supplier<? extends Object[]>)InstantPatternThreadLocalCachedFormatter::createEpochInstantAndBuffer);
        this.formatter = formatter;
        this.epochInstantExtractor = epochInstantExtractor;
        this.precision = precision;
    }
    
    static InstantPatternThreadLocalCachedFormatter ofMilliPrecision(final InstantPatternFormatter formatter) {
        final ChronoUnit precision = effectivePrecision(formatter, ChronoUnit.MILLIS);
        return new InstantPatternThreadLocalCachedFormatter(formatter, Instant::getEpochMillisecond, precision);
    }
    
    static InstantPatternThreadLocalCachedFormatter ofSecondPrecision(final InstantPatternFormatter formatter) {
        final ChronoUnit precision = effectivePrecision(formatter, ChronoUnit.SECONDS);
        return new InstantPatternThreadLocalCachedFormatter(formatter, Instant::getEpochSecond, precision);
    }
    
    private static ChronoUnit effectivePrecision(final InstantFormatter formatter, final ChronoUnit cachePrecision) {
        final ChronoUnit formatterPrecision = formatter.getPrecision();
        final int comparison = cachePrecision.compareTo(formatterPrecision);
        if (comparison == 0) {
            return formatterPrecision;
        }
        if (comparison > 0) {
            final String message = String.format("instant formatter `%s` is of `%s` precision, whereas the requested cache precision is `%s`", formatter, formatterPrecision, cachePrecision);
            throw new IllegalArgumentException(message);
        }
        return cachePrecision;
    }
    
    @Override
    public ChronoUnit getPrecision() {
        return this.precision;
    }
    
    @Override
    public void formatTo(final StringBuilder buffer, final Instant instant) {
        Objects.requireNonNull(buffer, "buffer");
        Objects.requireNonNull(instant, "instant");
        final Object[] epochInstantAndBuffer = this.epochInstantAndBufferRef.get();
        final long prevEpochInstant = (long)epochInstantAndBuffer[0];
        final StringBuilder localBuffer = (StringBuilder)epochInstantAndBuffer[1];
        final long nextEpochInstant = this.epochInstantExtractor.apply(instant);
        if (prevEpochInstant != nextEpochInstant) {
            epochInstantAndBuffer[0] = nextEpochInstant;
            localBuffer.setLength();
            this.formatter.formatTo(localBuffer, instant);
        }
        buffer.append((CharSequence)localBuffer);
    }
    
    @Override
    public String getPattern() {
        return this.formatter.getPattern();
    }
    
    @Override
    public Locale getLocale() {
        return this.formatter.getLocale();
    }
    
    @Override
    public TimeZone getTimeZone() {
        return this.formatter.getTimeZone();
    }
}
