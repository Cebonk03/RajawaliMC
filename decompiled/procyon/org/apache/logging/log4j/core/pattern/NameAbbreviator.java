// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.logging.log4j.core.pattern;

import java.util.Arrays;
import java.util.List;
import java.util.ArrayList;
import org.apache.logging.log4j.core.util.Integers;
import org.apache.logging.log4j.util.PerformanceSensitive;

@PerformanceSensitive({ "allocation" })
public abstract class NameAbbreviator
{
    private static final NameAbbreviator DEFAULT;
    
    public static NameAbbreviator getAbbreviator(final String pattern) {
        if (pattern.length() <= 0) {
            return NameAbbreviator.DEFAULT;
        }
        final String trimmed = pattern.trim();
        if (trimmed.isEmpty()) {
            return NameAbbreviator.DEFAULT;
        }
        final NameAbbreviator dwa = DynamicWordAbbreviator.create(trimmed);
        if (dwa != null) {
            return dwa;
        }
        boolean isNegativeNumber;
        String number;
        if (trimmed.length() > 1 && trimmed.charAt(0) == '-') {
            isNegativeNumber = true;
            number = trimmed.substring(1);
        }
        else {
            isNegativeNumber = false;
            number = trimmed;
        }
        int i;
        for (i = 0; i < number.length() && number.charAt(i) >= '0' && number.charAt(i) <= '9'; ++i) {}
        if (i == number.length()) {
            return new MaxElementAbbreviator(Integers.parseInt(number), isNegativeNumber ? MaxElementAbbreviator.Strategy.DROP : MaxElementAbbreviator.Strategy.RETAIN);
        }
        final List<NameAbbreviator.PatternAbbreviatorFragment> fragments = new ArrayList<NameAbbreviator.PatternAbbreviatorFragment>(5);
        for (int pos = 0; pos < trimmed.length() && pos >= 0; ++pos) {
            int ellipsisPos = pos;
            int charCount;
            if (trimmed.charAt(pos) == '*') {
                charCount = Integer.MAX_VALUE;
                ++ellipsisPos;
            }
            else if (trimmed.charAt(pos) >= '0' && trimmed.charAt(pos) <= '9') {
                charCount = trimmed.charAt(pos) - '0';
                ++ellipsisPos;
            }
            else {
                charCount = 0;
            }
            char ellipsis = '\0';
            if (ellipsisPos < trimmed.length()) {
                ellipsis = trimmed.charAt(ellipsisPos);
                if (ellipsis == '.') {
                    ellipsis = '\0';
                }
            }
            fragments.add(new NameAbbreviator.PatternAbbreviatorFragment(charCount, ellipsis));
            pos = trimmed.indexOf(46, pos);
            if (pos == -1) {
                break;
            }
        }
        return new PatternAbbreviator(fragments);
    }
    
    public static NameAbbreviator getDefaultAbbreviator() {
        return NameAbbreviator.DEFAULT;
    }
    
    public abstract void abbreviate(final String original, final StringBuilder destination);
    
    static {
        DEFAULT = new NOPAbbreviator();
    }
    
    private static class NOPAbbreviator extends NameAbbreviator
    {
        public NOPAbbreviator() {
        }
        
        @Override
        public void abbreviate(final String original, final StringBuilder destination) {
            destination.append(original);
        }
    }
    
    private static class MaxElementAbbreviator extends NameAbbreviator
    {
        private final int count;
        private final MaxElementAbbreviator.Strategy strategy;
        
        public MaxElementAbbreviator(final int count, final MaxElementAbbreviator.Strategy strategy) {
            this.count = Math.max(count, strategy.minCount);
            this.strategy = strategy;
        }
        
        @Override
        public void abbreviate(final String original, final StringBuilder destination) {
            this.strategy.abbreviate(this.count, original, destination);
        }
    }
    
    private static final class PatternAbbreviator extends NameAbbreviator
    {
        private final NameAbbreviator.PatternAbbreviatorFragment[] fragments;
        
        PatternAbbreviator(final List<NameAbbreviator.PatternAbbreviatorFragment> fragments) {
            if (fragments.isEmpty()) {
                throw new IllegalArgumentException("fragments must have at least one element");
            }
            this.fragments = fragments.toArray(NameAbbreviator.PatternAbbreviatorFragment.EMPTY_ARRAY);
        }
        
        @Override
        public void abbreviate(final String original, final StringBuilder destination) {
            for (int originalIndex = 0, iteration = 0, originalLength = original.length(); originalIndex >= 0 && originalIndex < originalLength; originalIndex = this.fragment(iteration++).abbreviate(original, originalIndex, destination)) {}
        }
        
        NameAbbreviator.PatternAbbreviatorFragment fragment(final int index) {
            return this.fragments[Math.min(index, this.fragments.length - 1)];
        }
        
        @Override
        public String toString() {
            return String.format("%s[fragments=%s]", this.getClass().getSimpleName(), Arrays.toString(this.fragments));
        }
    }
}
