// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.logging.log4j.core.util.internal.instant;

import org.apache.logging.log4j.util.BiConsumer;
import org.apache.logging.log4j.util.Strings;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAccessor;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Comparator;
import java.util.function.Function;
import java.util.stream.Stream;
import org.apache.logging.log4j.core.time.MutableInstant;
import java.util.Objects;
import org.apache.logging.log4j.core.time.Instant;
import java.util.TimeZone;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicReference;
import java.time.temporal.ChronoUnit;

final class InstantPatternDynamicFormatter implements InstantPatternFormatter
{
    static final ChronoUnit PRECISION_THRESHOLD;
    private final AtomicReference<TimestampedFormatter> timestampedFormatterRef;
    
    InstantPatternDynamicFormatter(final String pattern, final Locale locale, final TimeZone timeZone) {
        final TimestampedFormatter timestampedFormatter = createTimestampedFormatter(pattern, locale, timeZone, null);
        this.timestampedFormatterRef = new AtomicReference<TimestampedFormatter>(timestampedFormatter);
    }
    
    @Override
    public String getPattern() {
        return this.timestampedFormatterRef.get().formatter.getPattern();
    }
    
    @Override
    public Locale getLocale() {
        return this.timestampedFormatterRef.get().formatter.getLocale();
    }
    
    @Override
    public TimeZone getTimeZone() {
        return this.timestampedFormatterRef.get().formatter.getTimeZone();
    }
    
    @Override
    public ChronoUnit getPrecision() {
        return this.timestampedFormatterRef.get().formatter.getPrecision();
    }
    
    @Override
    public void formatTo(final StringBuilder buffer, final Instant instant) {
        Objects.requireNonNull(buffer, "buffer");
        Objects.requireNonNull(instant, "instant");
        this.getEffectiveFormatter(instant).formatTo(buffer, instant);
    }
    
    private InstantPatternFormatter getEffectiveFormatter(final Instant instant) {
        final TimestampedFormatter oldTimestampedFormatter = this.timestampedFormatterRef.get();
        final long instantEpochMinutes = toEpochMinutes(instant);
        final InstantPatternFormatter oldFormatter = oldTimestampedFormatter.formatter;
        if (oldTimestampedFormatter.instantEpochMinutes == instantEpochMinutes) {
            return oldFormatter;
        }
        final TimestampedFormatter newTimestampedFormatter = createTimestampedFormatter(oldFormatter.getPattern(), oldFormatter.getLocale(), oldFormatter.getTimeZone(), instant);
        this.timestampedFormatterRef.compareAndSet(oldTimestampedFormatter, newTimestampedFormatter);
        return newTimestampedFormatter.formatter;
    }
    
    private static TimestampedFormatter createTimestampedFormatter(final String pattern, final Locale locale, final TimeZone timeZone, Instant creationInstant) {
        if (creationInstant == null) {
            creationInstant = new MutableInstant();
            final java.time.Instant currentInstant = java.time.Instant.now();
            ((MutableInstant)creationInstant).initFromEpochSecond(currentInstant.getEpochSecond(), creationInstant.getNanoOfSecond());
        }
        final InstantPatternFormatter formatter = createFormatter(pattern, locale, timeZone, InstantPatternDynamicFormatter.PRECISION_THRESHOLD, creationInstant);
        final long creationInstantEpochMinutes = toEpochMinutes(creationInstant);
        return new TimestampedFormatter(creationInstantEpochMinutes, formatter);
    }
    
    private static InstantPatternFormatter createFormatter(final String pattern, final Locale locale, final TimeZone timeZone, final ChronoUnit precisionThreshold, final Instant creationInstant) {
        final List<PatternSequence> sequences = sequencePattern(pattern, precisionThreshold);
        final InstantPatternFormatter[] formatters = sequences.stream().map(sequence -> {
            final InstantPatternFormatter formatter = sequence.createFormatter(locale, timeZone);
            final boolean constant = sequence.isConstantForDurationOf(precisionThreshold);
            if (!constant) {
                return formatter;
            }
            else {
                final StringBuilder buffer = new StringBuilder();
                formatter.formatTo(buffer, creationInstant);
                final String formattedInstant = buffer.toString();
                return new AbstractFormatter(formatter.getPattern(), locale, timeZone, formatter.getPrecision()) {
                    final /* synthetic */ String val$formattedInstant;
                    
                    @Override
                    public void formatTo(final StringBuilder buffer, final Instant instant) {
                        buffer.append(this.val$formattedInstant);
                    }
                };
            }
        }).toArray(InstantPatternFormatter[]::new);
        switch (formatters.length) {
            case 0: {
                return (InstantPatternFormatter)new InstantPatternDynamicFormatter.InstantPatternDynamicFormatter$2(pattern, locale, timeZone, ChronoUnit.FOREVER);
            }
            case 1: {
                return formatters[0];
            }
            case 2: {
                final InstantPatternFormatter first = formatters[0];
                final InstantPatternFormatter second = formatters[1];
                return new AbstractFormatter(pattern, locale, timeZone, min(first.getPrecision(), second.getPrecision())) {
                    @Override
                    public void formatTo(final StringBuilder buffer, final Instant instant) {
                        first.formatTo(buffer, instant);
                        second.formatTo(buffer, instant);
                    }
                };
            }
            default: {
                final ChronoUnit precision = Stream.of(formatters).map((Function<? super InstantPatternFormatter, ? extends ChronoUnit>)InstantFormatter::getPrecision).min(Comparator.comparing((Function<? super ChronoUnit, ? extends Comparable>)ChronoUnit::getDuration)).get();
                return (InstantPatternFormatter)new InstantPatternDynamicFormatter.InstantPatternDynamicFormatter$4(pattern, locale, timeZone, precision, formatters);
            }
        }
    }
    
    private static ChronoUnit min(final ChronoUnit left, final ChronoUnit right) {
        return (left.getDuration().compareTo(right.getDuration()) < 0) ? left : right;
    }
    
    static List<PatternSequence> sequencePattern(final String pattern, final ChronoUnit precisionThreshold) {
        final List<PatternSequence> sequences = sequencePattern(pattern);
        return mergeFactories(sequences, precisionThreshold);
    }
    
    private static List<PatternSequence> sequencePattern(final String pattern) {
        if (pattern.isEmpty()) {
            return Collections.emptyList();
        }
        final List<PatternSequence> sequences = new ArrayList<PatternSequence>();
        int startIndex = 0;
        while (startIndex < pattern.length()) {
            final char c = pattern.charAt(startIndex);
            final boolean dynamic = isDynamicPatternLetter(c);
            if (dynamic) {
                int endIndex;
                for (endIndex = startIndex + 1; endIndex < pattern.length() && pattern.charAt(endIndex) == c; ++endIndex) {}
                final String sequenceContent = pattern.substring(startIndex, endIndex);
                PatternSequence sequence = null;
                switch (c) {
                    case 's': {
                        sequence = new SecondPatternSequence(sequenceContent.length(), "", 0);
                        break;
                    }
                    case 'S': {
                        sequence = new SecondPatternSequence(0, "", sequenceContent.length());
                        break;
                    }
                    default: {
                        sequence = new DynamicPatternSequence(sequenceContent);
                        break;
                    }
                }
                sequences.add(sequence);
                startIndex = endIndex;
            }
            else if (c == '\'') {
                int endIndex = startIndex + 1;
                while (endIndex < pattern.length()) {
                    if (pattern.charAt(endIndex) == '\'') {
                        if (endIndex + 1 >= pattern.length() || pattern.charAt(endIndex + 1) != '\'') {
                            break;
                        }
                        endIndex += 2;
                    }
                    else {
                        ++endIndex;
                    }
                }
                if (endIndex >= pattern.length()) {
                    endIndex = -1;
                }
                final PatternSequence sequence2 = getStaticPatternSequence(pattern, startIndex, endIndex);
                sequences.add(sequence2);
                startIndex = endIndex + 1;
            }
            else {
                final PatternSequence sequence3 = new StaticPatternSequence("" + c);
                sequences.add(sequence3);
                ++startIndex;
            }
        }
        return sequences;
    }
    
    private static PatternSequence getStaticPatternSequence(final String pattern, final int startIndex, final int endIndex) {
        if (endIndex < 0) {
            final String message = String.format("pattern ends with an incomplete string literal that started at index %d: `%s`", startIndex, pattern);
            throw new IllegalArgumentException(message);
        }
        final String sequenceLiteral = (startIndex + 1 == endIndex) ? "'" : pattern.substring(startIndex + 1, endIndex).replace("''", "'");
        return new StaticPatternSequence(sequenceLiteral);
    }
    
    private static boolean isDynamicPatternLetter(final char c) {
        return "GuyDMLdgQqYwWEecFaBhKkHmsSAnNVvzOXxZ".indexOf(c) >= 0;
    }
    
    private static List<PatternSequence> mergeFactories(final List<PatternSequence> sequences, final ChronoUnit precisionThreshold) {
        if (sequences.size() < 2) {
            return sequences;
        }
        final List<PatternSequence> mergedSequences = new ArrayList<PatternSequence>();
        PatternSequence currentFactory = sequences.get(0);
        for (int i = 1; i < sequences.size(); ++i) {
            final PatternSequence nextFactory = sequences.get(i);
            final PatternSequence mergedFactory = currentFactory.tryMerge(nextFactory, precisionThreshold);
            if (mergedFactory == null) {
                mergedSequences.add(currentFactory);
                currentFactory = nextFactory;
            }
            else {
                currentFactory = mergedFactory;
            }
        }
        mergedSequences.add(currentFactory);
        return mergedSequences;
    }
    
    private static long toEpochMinutes(final Instant instant) {
        return instant.getEpochSecond() / 60L;
    }
    
    private static TemporalAccessor toTemporalAccessor(final Instant instant) {
        return (instant instanceof TemporalAccessor) ? instant : java.time.Instant.ofEpochSecond(instant.getEpochSecond(), instant.getNanoOfSecond());
    }
    
    static {
        PRECISION_THRESHOLD = ChronoUnit.MINUTES;
    }
    
    private static final class TimestampedFormatter
    {
        private final long instantEpochMinutes;
        private final InstantPatternFormatter formatter;
        
        private TimestampedFormatter(final long instantEpochMinutes, final InstantPatternFormatter formatter) {
            this.instantEpochMinutes = instantEpochMinutes;
            this.formatter = formatter;
        }
    }
    
    private abstract static class AbstractFormatter implements InstantPatternFormatter
    {
        private final String pattern;
        private final Locale locale;
        private final TimeZone timeZone;
        private final ChronoUnit precision;
        
        AbstractFormatter(final String pattern, final Locale locale, final TimeZone timeZone, final ChronoUnit precision) {
            this.pattern = pattern;
            this.locale = locale;
            this.timeZone = timeZone;
            this.precision = precision;
        }
        
        @Override
        public ChronoUnit getPrecision() {
            return this.precision;
        }
        
        @Override
        public String getPattern() {
            return this.pattern;
        }
        
        @Override
        public Locale getLocale() {
            return this.locale;
        }
        
        @Override
        public TimeZone getTimeZone() {
            return this.timeZone;
        }
    }
    
    abstract static class PatternSequence
    {
        final String pattern;
        final ChronoUnit precision;
        
        PatternSequence(final String pattern, final ChronoUnit precision) {
            assert !"''".equals(pattern);
            DateTimeFormatter.ofPattern(pattern);
            this.pattern = pattern;
            this.precision = precision;
        }
        
        abstract InstantPatternFormatter createFormatter(final Locale locale, final TimeZone timeZone);
        
        abstract PatternSequence tryMerge(final PatternSequence other, final ChronoUnit thresholdPrecision);
        
        boolean isConstantForDurationOf(final ChronoUnit thresholdPrecision) {
            return this.precision.compareTo(thresholdPrecision) >= 0;
        }
        
        static String escapeLiteral(final String literal) {
            return literal.isEmpty() ? "" : ("'" + literal.replace("'", "''") + "'");
        }
        
        static String mergePatterns(final String left, final String right) {
            if (left.isEmpty()) {
                return right;
            }
            if (right.isEmpty()) {
                return left;
            }
            if (left.charAt(left.length() - 1) == '\'' && right.charAt(0) == '\'') {
                return left.substring(0, left.length() - 1) + right.substring(1);
            }
            return left + right;
        }
        
        @Override
        public boolean equals(final Object object) {
            if (this == object) {
                return true;
            }
            if (object == null || this.getClass() != object.getClass()) {
                return false;
            }
            final PatternSequence sequence = (PatternSequence)object;
            return Objects.equals(this.pattern, sequence.pattern) && this.precision == sequence.precision;
        }
        
        @Override
        public int hashCode() {
            return Objects.hash(this.pattern, this.precision);
        }
        
        @Override
        public String toString() {
            return this.getClass().getSimpleName() + "[pattern='" + this.pattern + '\'' + ", precision=" + this.precision + ']';
        }
    }
    
    static final class StaticPatternSequence extends PatternSequence
    {
        private final String literal;
        
        StaticPatternSequence(final String literal) {
            super(PatternSequence.escapeLiteral(literal), ChronoUnit.FOREVER);
            this.literal = literal;
        }
        
        @Override
        InstantPatternFormatter createFormatter(final Locale locale, final TimeZone timeZone) {
            return (InstantPatternFormatter)new StaticPatternSequence.InstantPatternDynamicFormatter$StaticPatternSequence$1(this, this.pattern, locale, timeZone, this.precision);
        }
        
        @Override
        PatternSequence tryMerge(final PatternSequence other, final ChronoUnit thresholdPrecision) {
            if (other instanceof StaticPatternSequence) {
                final StaticPatternSequence otherStatic = (StaticPatternSequence)other;
                return new StaticPatternSequence(PatternSequence.mergePatterns(this.literal, otherStatic.literal));
            }
            if (other instanceof DynamicPatternSequence) {
                final DynamicPatternSequence otherDtf = (DynamicPatternSequence)other;
                return new DynamicPatternSequence(PatternSequence.mergePatterns(this.pattern, otherDtf.pattern), otherDtf.precision);
            }
            return null;
        }
    }
    
    static final class DynamicPatternSequence extends PatternSequence
    {
        DynamicPatternSequence(final String singlePattern) {
            this(singlePattern, patternPrecision(singlePattern));
        }
        
        DynamicPatternSequence(final String pattern, final ChronoUnit precision) {
            super(pattern, precision);
        }
        
        @Override
        InstantPatternFormatter createFormatter(final Locale locale, final TimeZone timeZone) {
            final DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern(this.pattern, locale).withZone(timeZone.toZoneId());
            return new AbstractFormatter(this.pattern, locale, timeZone, this.precision) {
                @Override
                public void formatTo(final StringBuilder buffer, final Instant instant) {
                    final TemporalAccessor instantAccessor = toTemporalAccessor(instant);
                    dateTimeFormatter.formatTo(instantAccessor, buffer);
                }
            };
        }
        
        @Override
        PatternSequence tryMerge(final PatternSequence other, final ChronoUnit thresholdPrecision) {
            if (other instanceof DynamicPatternSequence) {
                final DynamicPatternSequence otherDtf = (DynamicPatternSequence)other;
                if (this.isConstantForDurationOf(thresholdPrecision) == otherDtf.isConstantForDurationOf(thresholdPrecision)) {
                    final ChronoUnit precision = (this.precision.getDuration().compareTo(otherDtf.precision.getDuration()) < 0) ? this.precision : otherDtf.precision;
                    return new DynamicPatternSequence(PatternSequence.mergePatterns(this.pattern, otherDtf.pattern), precision);
                }
            }
            if (other instanceof StaticPatternSequence) {
                final StaticPatternSequence otherStatic = (StaticPatternSequence)other;
                return new DynamicPatternSequence(PatternSequence.mergePatterns(this.pattern, otherStatic.pattern), this.precision);
            }
            return null;
        }
        
        private static ChronoUnit patternPrecision(final String singlePattern) {
            validateContent(singlePattern);
            final String paddingRemovedContent = removePadding(singlePattern);
            if (paddingRemovedContent.matches("G+")) {
                return ChronoUnit.ERAS;
            }
            if (paddingRemovedContent.matches("[uyY]+")) {
                return ChronoUnit.YEARS;
            }
            if (paddingRemovedContent.matches("[MLQq]+")) {
                return ChronoUnit.MONTHS;
            }
            if (paddingRemovedContent.matches("w+")) {
                return ChronoUnit.WEEKS;
            }
            if (paddingRemovedContent.matches("[DdgEecFW]+")) {
                return ChronoUnit.DAYS;
            }
            if (paddingRemovedContent.matches("[aBhKkH]+")) {
                return ChronoUnit.HOURS;
            }
            if (paddingRemovedContent.contains("m") || paddingRemovedContent.matches("[ZxXOzVv]+")) {
                return ChronoUnit.MINUTES;
            }
            if (paddingRemovedContent.contains("s")) {
                return ChronoUnit.SECONDS;
            }
            if (paddingRemovedContent.matches("S{1,3}") || paddingRemovedContent.contains("A")) {
                return ChronoUnit.MILLIS;
            }
            if (paddingRemovedContent.matches("S{4,6}")) {
                return ChronoUnit.MICROS;
            }
            if (paddingRemovedContent.matches("S{7,9}") || paddingRemovedContent.matches("[nN]+")) {
                return ChronoUnit.NANOS;
            }
            final String message = String.format("unrecognized pattern: `%s`", singlePattern);
            throw new IllegalArgumentException(message);
        }
        
        private static void validateContent(final String content) {
            final String paddingRemovedContent = removePadding(content);
            if (paddingRemovedContent.isEmpty()) {
                final String message = String.format("empty content: `%s`", content);
                throw new IllegalArgumentException(message);
            }
            final char letter = paddingRemovedContent.charAt(0);
            final boolean dynamic = isDynamicPatternLetter(letter);
            if (!dynamic) {
                final String message2 = String.format("pattern sequence doesn't start with a dynamic pattern letter: `%s`", content);
                throw new IllegalArgumentException(message2);
            }
            final boolean repeated = paddingRemovedContent.matches("^(\\Q" + letter + "\\E)+$");
            if (!repeated) {
                final String message3 = String.format("was expecting letter `%c` to be repeated through the entire pattern sequence: `%s`", letter, content);
                throw new IllegalArgumentException(message3);
            }
        }
        
        private static String removePadding(final String content) {
            return content.replaceAll("^p+", "");
        }
    }
    
    static class SecondPatternSequence extends PatternSequence
    {
        private static final int[] POWERS_OF_TEN;
        private final int secondDigits;
        private final String separator;
        private final int fractionalDigits;
        
        SecondPatternSequence(final int secondDigits, final String separator, final int fractionalDigits) {
            super(createPattern(secondDigits, separator, fractionalDigits), determinePrecision(secondDigits, fractionalDigits));
            final int maxSecondDigits = 2;
            if (secondDigits > 2) {
                final String message = String.format("More than %d `s` pattern letters are not supported, found: %d", 2, secondDigits);
                throw new IllegalArgumentException(message);
            }
            final int maxFractionalDigits = 9;
            if (fractionalDigits > 9) {
                final String message2 = String.format("More than %d `S` pattern letters are not supported, found: %d", 9, fractionalDigits);
                throw new IllegalArgumentException(message2);
            }
            this.secondDigits = secondDigits;
            this.separator = separator;
            this.fractionalDigits = fractionalDigits;
        }
        
        private static String createPattern(final int secondDigits, final String separator, final int fractionalDigits) {
            return Strings.repeat("s", secondDigits) + PatternSequence.escapeLiteral(separator) + Strings.repeat("S", fractionalDigits);
        }
        
        private static ChronoUnit determinePrecision(final int secondDigits, final int digits) {
            if (digits > 6) {
                return ChronoUnit.NANOS;
            }
            if (digits > 3) {
                return ChronoUnit.MICROS;
            }
            if (digits > 0) {
                return ChronoUnit.MILLIS;
            }
            return (secondDigits > 0) ? ChronoUnit.SECONDS : ChronoUnit.FOREVER;
        }
        
        private static void formatUnpaddedSeconds(final StringBuilder buffer, final Instant instant) {
            buffer.append(instant.getEpochSecond() % 60L);
        }
        
        private static void formatPaddedSeconds(final StringBuilder buffer, final Instant instant) {
            final long secondsInMinute = instant.getEpochSecond() % 60L;
            buffer.append((char)(secondsInMinute / 10L + 48L));
            buffer.append((char)(secondsInMinute % 10L + 48L));
        }
        
        private void formatFractionalDigits(final StringBuilder buffer, final Instant instant) {
            final int nanos = instant.getNanoOfSecond();
            int moreDigits = 0;
            for (int idx = 0; idx < this.fractionalDigits; ++idx) {
                final int digits = moreDigits;
                moreDigits = nanos / SecondPatternSequence.POWERS_OF_TEN[idx];
                buffer.append((char)(48 + moreDigits - 10 * digits));
            }
        }
        
        private static void formatMillis(final StringBuilder buffer, final Instant instant) {
            final int ms = instant.getNanoOfSecond() / 1000000;
            final int cs = ms / 10;
            final int ds = cs / 10;
            buffer.append((char)(48 + ds));
            buffer.append((char)(48 + cs - 10 * ds));
            buffer.append((char)(48 + ms - 10 * cs));
        }
        
        @Override
        InstantPatternFormatter createFormatter(final Locale locale, final TimeZone timeZone) {
            final BiConsumer<StringBuilder, Instant> secondDigitsFormatter = (this.secondDigits == 2) ? SecondPatternSequence::formatPaddedSeconds : SecondPatternSequence::formatUnpaddedSeconds;
            final BiConsumer<StringBuilder, Instant> fractionDigitsFormatter = (this.fractionalDigits == 3) ? SecondPatternSequence::formatMillis : this::formatFractionalDigits;
            if (this.secondDigits == 0) {
                return (InstantPatternFormatter)new SecondPatternSequence.InstantPatternDynamicFormatter$SecondPatternSequence$1(this, this.pattern, locale, timeZone, this.precision, (BiConsumer)fractionDigitsFormatter);
            }
            if (this.fractionalDigits == 0) {
                return new AbstractFormatter(this.pattern, locale, timeZone, this.precision) {
                    @Override
                    public void formatTo(final StringBuilder buffer, final Instant instant) {
                        secondDigitsFormatter.accept(buffer, instant);
                        buffer.append(SecondPatternSequence.this.separator);
                    }
                };
            }
            return (InstantPatternFormatter)new SecondPatternSequence.InstantPatternDynamicFormatter$SecondPatternSequence$3(this, this.pattern, locale, timeZone, this.precision, (BiConsumer)secondDigitsFormatter, (BiConsumer)fractionDigitsFormatter);
        }
        
        @Override
        PatternSequence tryMerge(final PatternSequence other, final ChronoUnit thresholdPrecision) {
            if (other instanceof StaticPatternSequence) {
                final StaticPatternSequence staticOther = (StaticPatternSequence)other;
                if (this.fractionalDigits == 0) {
                    return new SecondPatternSequence(this.secondDigits, this.separator + staticOther.literal, this.fractionalDigits);
                }
            }
            if (other instanceof SecondPatternSequence) {
                final SecondPatternSequence secondOther = (SecondPatternSequence)other;
                if (secondOther.secondDigits == 0 && secondOther.separator.isEmpty()) {
                    return new SecondPatternSequence(this.secondDigits, this.separator, this.fractionalDigits + secondOther.fractionalDigits);
                }
            }
            return null;
        }
        
        static {
            POWERS_OF_TEN = new int[] { 100000000, 10000000, 1000000, 100000, 10000, 1000, 100, 10, 1 };
        }
    }
}
