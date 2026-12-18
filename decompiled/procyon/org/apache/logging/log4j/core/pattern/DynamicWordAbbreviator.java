// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.logging.log4j.core.pattern;

import java.util.Arrays;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class DynamicWordAbbreviator extends NameAbbreviator
{
    private final int rightWordCount;
    
    static DynamicWordAbbreviator create(final String pattern) {
        if (pattern != null) {
            final Matcher matcher = Pattern.compile("1\\.([1-9][0-9]*)\\*").matcher(pattern);
            if (matcher.matches()) {
                return new DynamicWordAbbreviator(Integer.parseInt(matcher.group(1)));
            }
        }
        return null;
    }
    
    private DynamicWordAbbreviator(final int rightWordCount) {
        this.rightWordCount = rightWordCount;
    }
    
    @Override
    public void abbreviate(final String original, final StringBuilder destination) {
        if (original == null || destination == null) {
            return;
        }
        final String[] words = split(original, '.');
        final int wordCount = words.length;
        if (this.rightWordCount >= wordCount) {
            destination.append(original);
            return;
        }
        final int lastAbbrevIdx = wordCount - this.rightWordCount;
        for (int i = 0; i < wordCount; ++i) {
            if (i >= lastAbbrevIdx) {
                destination.append(words[i]);
                if (i < wordCount - 1) {
                    destination.append(".");
                }
            }
            else if (words[i].length() > 0) {
                destination.append(words[i].charAt(0)).append(".");
            }
        }
    }
    
    static String[] split(final String input, final char delim) {
        if (input == null) {
            return null;
        }
        if (input.isEmpty()) {
            return new String[0];
        }
        final int countDelim = input.chars().filter(c -> c == delim).map(c -> 1).sum();
        final String[] tokens = new String[countDelim + 1];
        int countToken = 0;
        int idxBegin = 0;
        for (int idxDelim = 0; (idxDelim = input.indexOf(delim, idxBegin)) > -1; idxBegin = idxDelim + 1) {
            if (idxBegin < idxDelim) {
                tokens[countToken++] = input.substring(idxBegin, idxDelim);
            }
        }
        if (idxBegin < input.length()) {
            tokens[countToken++] = input.substring(idxBegin);
        }
        if (countToken < tokens.length) {
            return Arrays.copyOf(tokens, countToken);
        }
        return tokens;
    }
}
