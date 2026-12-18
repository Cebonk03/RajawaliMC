// 
// Decompiled by Procyon v0.6.0
// 

package com.google.common.base;

import java.util.stream.StreamSupport;
import java.util.stream.Stream;
import java.util.Collections;
import java.util.ArrayList;
import java.util.List;
import java.util.Iterator;
import com.google.common.annotations.GwtIncompatible;
import java.util.regex.Pattern;
import com.google.common.annotations.GwtCompatible;

@GwtCompatible
public final class Splitter
{
    private final CharMatcher trimmer;
    private final boolean omitEmptyStrings;
    private final Strategy strategy;
    private final int limit;
    
    private Splitter(final Strategy strategy) {
        this(strategy, false, CharMatcher.none(), Integer.MAX_VALUE);
    }
    
    private Splitter(final Strategy strategy, final boolean omitEmptyStrings, final CharMatcher trimmer, final int limit) {
        this.strategy = strategy;
        this.omitEmptyStrings = omitEmptyStrings;
        this.trimmer = trimmer;
        this.limit = limit;
    }
    
    public static Splitter on(final char separator) {
        return on(CharMatcher.is(separator));
    }
    
    public static Splitter on(final CharMatcher separatorMatcher) {
        Preconditions.checkNotNull(separatorMatcher);
        return new Splitter((splitter, toSplit) -> new SplittingIterator(splitter, toSplit) {
            final /* synthetic */ CharMatcher val$separatorMatcher;
            
            @Override
            int separatorStart(final int start) {
                return this.val$separatorMatcher.indexIn(this.toSplit, start);
            }
            
            @Override
            int separatorEnd(final int separatorPosition) {
                return separatorPosition + 1;
            }
        });
    }
    
    public static Splitter on(final String separator) {
        Preconditions.checkArgument(separator.length() != 0, (Object)"The separator may not be the empty string.");
        if (separator.length() == 1) {
            return on(separator.charAt(0));
        }
        return new Splitter((splitter, toSplit) -> new Splitter.Splitter$2(splitter, toSplit, separator));
    }
    
    @GwtIncompatible
    public static Splitter on(final Pattern separatorPattern) {
        return onPatternInternal(new JdkPattern(separatorPattern));
    }
    
    static Splitter onPatternInternal(final CommonPattern separatorPattern) {
        Preconditions.checkArgument(!separatorPattern.matcher("").matches(), "The pattern may not match the empty string: %s", separatorPattern);
        return new Splitter((splitter, toSplit) -> {
            final CommonMatcher matcher = separatorPattern.matcher(toSplit);
            return new Splitter.Splitter$3(splitter, toSplit, matcher);
        });
    }
    
    @GwtIncompatible
    public static Splitter onPattern(final String separatorPattern) {
        return onPatternInternal(Platform.compilePattern(separatorPattern));
    }
    
    public static Splitter fixedLength(final int length) {
        Preconditions.checkArgument(length > 0, (Object)"The length may not be less than 1");
        return new Splitter((splitter, toSplit) -> new Splitter.Splitter$4(splitter, toSplit, length));
    }
    
    public Splitter omitEmptyStrings() {
        return new Splitter(this.strategy, true, this.trimmer, this.limit);
    }
    
    public Splitter limit(final int maxItems) {
        Preconditions.checkArgument(maxItems > 0, "must be greater than zero: %s", maxItems);
        return new Splitter(this.strategy, this.omitEmptyStrings, this.trimmer, maxItems);
    }
    
    public Splitter trimResults() {
        return this.trimResults(CharMatcher.whitespace());
    }
    
    public Splitter trimResults(final CharMatcher trimmer) {
        Preconditions.checkNotNull(trimmer);
        return new Splitter(this.strategy, this.omitEmptyStrings, trimmer, this.limit);
    }
    
    public Iterable<String> split(final CharSequence sequence) {
        Preconditions.checkNotNull(sequence);
        return (Iterable<String>)new Splitter.Splitter$5(this, sequence);
    }
    
    private Iterator<String> splittingIterator(final CharSequence sequence) {
        return this.strategy.iterator(this, sequence);
    }
    
    public List<String> splitToList(final CharSequence sequence) {
        Preconditions.checkNotNull(sequence);
        final Iterator<String> iterator = this.splittingIterator(sequence);
        final List<String> result = new ArrayList<String>();
        while (iterator.hasNext()) {
            result.add(iterator.next());
        }
        return Collections.unmodifiableList((List<? extends String>)result);
    }
    
    public Stream<String> splitToStream(final CharSequence sequence) {
        return StreamSupport.stream(this.split(sequence).spliterator(), false);
    }
    
    public Splitter.MapSplitter withKeyValueSeparator(final String separator) {
        return this.withKeyValueSeparator(on(separator));
    }
    
    public Splitter.MapSplitter withKeyValueSeparator(final char separator) {
        return this.withKeyValueSeparator(on(separator));
    }
    
    public Splitter.MapSplitter withKeyValueSeparator(final Splitter keyValueSplitter) {
        return new Splitter.MapSplitter(this, keyValueSplitter, (Splitter$1)null);
    }
    
    private abstract static class SplittingIterator extends AbstractIterator<String>
    {
        final CharSequence toSplit;
        final CharMatcher trimmer;
        final boolean omitEmptyStrings;
        int offset;
        int limit;
        
        abstract int separatorStart(final int start);
        
        abstract int separatorEnd(final int separatorPosition);
        
        SplittingIterator(final Splitter splitter, final CharSequence toSplit) {
            this.offset = 0;
            this.trimmer = splitter.trimmer;
            this.omitEmptyStrings = splitter.omitEmptyStrings;
            this.limit = splitter.limit;
            this.toSplit = toSplit;
        }
        
        @Override
        protected String computeNext() {
            int nextStart = this.offset;
            while (this.offset != -1) {
                int start = nextStart;
                final int separatorPosition = this.separatorStart(this.offset);
                int end;
                if (separatorPosition == -1) {
                    end = this.toSplit.length();
                    this.offset = -1;
                }
                else {
                    end = separatorPosition;
                    this.offset = this.separatorEnd(separatorPosition);
                }
                if (this.offset == nextStart) {
                    ++this.offset;
                    if (this.offset <= this.toSplit.length()) {
                        continue;
                    }
                    this.offset = -1;
                }
                else {
                    while (start < end && this.trimmer.matches(this.toSplit.charAt(start))) {
                        ++start;
                    }
                    while (end > start && this.trimmer.matches(this.toSplit.charAt(end - 1))) {
                        --end;
                    }
                    if (!this.omitEmptyStrings || start != end) {
                        if (this.limit == 1) {
                            end = this.toSplit.length();
                            this.offset = -1;
                            while (end > start && this.trimmer.matches(this.toSplit.charAt(end - 1))) {
                                --end;
                            }
                        }
                        else {
                            --this.limit;
                        }
                        return this.toSplit.subSequence(start, end).toString();
                    }
                    nextStart = this.offset;
                }
            }
            return this.endOfData();
        }
    }
    
    private interface Strategy
    {
        Iterator<String> iterator(final Splitter splitter, final CharSequence toSplit);
    }
}
