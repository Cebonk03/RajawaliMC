// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.commons.lang3;

import org.apache.commons.lang3.function.ToBooleanBiFunction;

public abstract class Strings
{
    public static final Strings CI;
    public static final Strings CS;
    private final boolean ignoreCase;
    private final boolean nullIsLess;
    
    public static final Strings.Builder builder() {
        return new Strings.Builder((Strings.Strings$1)null);
    }
    
    private static boolean containsAny(final ToBooleanBiFunction<CharSequence, CharSequence> test, final CharSequence cs, final CharSequence... searchCharSequences) {
        if (StringUtils.isEmpty(cs) || ArrayUtils.isEmpty(searchCharSequences)) {
            return false;
        }
        for (final CharSequence searchCharSequence : searchCharSequences) {
            if (test.applyAsBoolean((Object)cs, (Object)searchCharSequence)) {
                return true;
            }
        }
        return false;
    }
    
    private static boolean eq(final Object o1, final Object o2) {
        return (o1 == null) ? (o2 == null) : o1.equals(o2);
    }
    
    private Strings(final boolean ignoreCase, final boolean nullIsLess) {
        this.ignoreCase = ignoreCase;
        this.nullIsLess = nullIsLess;
    }
    
    public String appendIfMissing(final String str, final CharSequence suffix, final CharSequence... suffixes) {
        if (str == null || StringUtils.isEmpty(suffix) || this.endsWith(str, suffix)) {
            return str;
        }
        if (ArrayUtils.isNotEmpty(suffixes)) {
            for (final CharSequence s : suffixes) {
                if (this.endsWith(str, s)) {
                    return str;
                }
            }
        }
        return str + (Object)suffix;
    }
    
    public abstract int compare(final String p0, final String p1);
    
    public abstract boolean contains(final CharSequence p0, final CharSequence p1);
    
    public boolean containsAny(final CharSequence cs, final CharSequence... searchCharSequences) {
        return containsAny((ToBooleanBiFunction<CharSequence, CharSequence>)this::contains, cs, searchCharSequences);
    }
    
    public boolean endsWith(final CharSequence str, final CharSequence suffix) {
        if (str == null || suffix == null) {
            return str == suffix;
        }
        final int sufLen = suffix.length();
        return sufLen <= str.length() && CharSequenceUtils.regionMatches(str, this.ignoreCase, str.length() - sufLen, suffix, 0, sufLen);
    }
    
    public boolean endsWithAny(final CharSequence sequence, final CharSequence... searchStrings) {
        if (StringUtils.isEmpty(sequence) || ArrayUtils.isEmpty(searchStrings)) {
            return false;
        }
        for (final CharSequence searchString : searchStrings) {
            if (this.endsWith(sequence, searchString)) {
                return true;
            }
        }
        return false;
    }
    
    public abstract boolean equals(final CharSequence p0, final CharSequence p1);
    
    public abstract boolean equals(final String p0, final String p1);
    
    public boolean equalsAny(final CharSequence string, final CharSequence... searchStrings) {
        if (ArrayUtils.isNotEmpty(searchStrings)) {
            for (final CharSequence next : searchStrings) {
                if (this.equals(string, next)) {
                    return true;
                }
            }
        }
        return false;
    }
    
    public int indexOf(final CharSequence seq, final CharSequence searchSeq) {
        return this.indexOf(seq, searchSeq, 0);
    }
    
    public abstract int indexOf(final CharSequence p0, final CharSequence p1, final int p2);
    
    public boolean isCaseSensitive() {
        return !this.ignoreCase;
    }
    
    boolean isNullIsLess() {
        return this.nullIsLess;
    }
    
    public int lastIndexOf(final CharSequence str, final CharSequence searchStr) {
        if (str == null) {
            return -1;
        }
        return this.lastIndexOf(str, searchStr, str.length());
    }
    
    public abstract int lastIndexOf(final CharSequence p0, final CharSequence p1, final int p2);
    
    public String prependIfMissing(final String str, final CharSequence prefix, final CharSequence... prefixes) {
        if (str == null || StringUtils.isEmpty(prefix) || this.startsWith(str, prefix)) {
            return str;
        }
        if (ArrayUtils.isNotEmpty(prefixes)) {
            for (final CharSequence p : prefixes) {
                if (this.startsWith(str, p)) {
                    return str;
                }
            }
        }
        return (Object)prefix + str;
    }
    
    public String remove(final String str, final String remove) {
        return this.replace(str, remove, "", -1);
    }
    
    public String removeEnd(final String str, final CharSequence remove) {
        if (StringUtils.isEmpty(str) || StringUtils.isEmpty(remove)) {
            return str;
        }
        if (this.endsWith(str, remove)) {
            return str.substring(0, str.length() - remove.length());
        }
        return str;
    }
    
    public String removeStart(final String str, final CharSequence remove) {
        if (str != null && this.startsWith(str, remove)) {
            return str.substring(StringUtils.length(remove));
        }
        return str;
    }
    
    public String replace(final String text, final String searchString, final String replacement) {
        return this.replace(text, searchString, replacement, -1);
    }
    
    public String replace(final String text, String searchString, final String replacement, int max) {
        if (StringUtils.isEmpty(text) || StringUtils.isEmpty(searchString) || replacement == null || max == 0) {
            return text;
        }
        if (this.ignoreCase) {
            searchString = searchString.toLowerCase();
        }
        int start = 0;
        int end = this.indexOf(text, searchString, start);
        if (end == -1) {
            return text;
        }
        final int replLength = searchString.length();
        int increase = Math.max(replacement.length() - replLength, 0);
        increase *= ((max < 0) ? 16 : Math.min(max, 64));
        final StringBuilder buf = new StringBuilder(text.length() + increase);
        while (end != -1) {
            buf.append(text, start, end).append(replacement);
            start = end + replLength;
            if (--max == 0) {
                break;
            }
            end = this.indexOf(text, searchString, start);
        }
        buf.append(text, start, text.length());
        return buf.toString();
    }
    
    public String replaceOnce(final String text, final String searchString, final String replacement) {
        return this.replace(text, searchString, replacement, 1);
    }
    
    public boolean startsWith(final CharSequence str, final CharSequence prefix) {
        if (str == null || prefix == null) {
            return str == prefix;
        }
        final int preLen = prefix.length();
        return preLen <= str.length() && CharSequenceUtils.regionMatches(str, this.ignoreCase, 0, prefix, 0, preLen);
    }
    
    public boolean startsWithAny(final CharSequence sequence, final CharSequence... searchStrings) {
        if (StringUtils.isEmpty(sequence) || ArrayUtils.isEmpty(searchStrings)) {
            return false;
        }
        for (final CharSequence searchString : searchStrings) {
            if (this.startsWith(sequence, searchString)) {
                return true;
            }
        }
        return false;
    }
    
    static {
        CI = new CiStrings(true, null);
        CS = new CsStrings(true, null);
    }
    
    private static final class CiStrings extends Strings
    {
        private CiStrings(final boolean nullIsLess) {
            super(true, nullIsLess, null);
        }
        
        @Override
        public int compare(final String s1, final String s2) {
            if (s1 == s2) {
                return 0;
            }
            if (s1 == null) {
                return this.isNullIsLess() ? -1 : 1;
            }
            if (s2 == null) {
                return this.isNullIsLess() ? 1 : -1;
            }
            return s1.compareToIgnoreCase(s2);
        }
        
        @Override
        public boolean contains(final CharSequence str, final CharSequence searchStr) {
            if (str == null || searchStr == null) {
                return false;
            }
            final int len = searchStr.length();
            for (int max = str.length() - len, i = 0; i <= max; ++i) {
                if (CharSequenceUtils.regionMatches(str, true, i, searchStr, 0, len)) {
                    return true;
                }
            }
            return false;
        }
        
        @Override
        public boolean equals(final CharSequence cs1, final CharSequence cs2) {
            return cs1 == cs2 || (cs1 != null && cs2 != null && cs1.length() == cs2.length() && CharSequenceUtils.regionMatches(cs1, true, 0, cs2, 0, cs1.length()));
        }
        
        @Override
        public boolean equals(final String s1, final String s2) {
            return (s1 == null) ? (s2 == null) : s1.equalsIgnoreCase(s2);
        }
        
        @Override
        public int indexOf(final CharSequence str, final CharSequence searchStr, int startPos) {
            if (str == null || searchStr == null) {
                return -1;
            }
            if (startPos < 0) {
                startPos = 0;
            }
            final int endLimit = str.length() - searchStr.length() + 1;
            if (startPos > endLimit) {
                return -1;
            }
            if (searchStr.length() == 0) {
                return startPos;
            }
            for (int i = startPos; i < endLimit; ++i) {
                if (CharSequenceUtils.regionMatches(str, true, i, searchStr, 0, searchStr.length())) {
                    return i;
                }
            }
            return -1;
        }
        
        @Override
        public int lastIndexOf(final CharSequence str, final CharSequence searchStr, int startPos) {
            if (str == null || searchStr == null) {
                return -1;
            }
            final int searchStrLength = searchStr.length();
            final int strLength = str.length();
            if (startPos > strLength - searchStrLength) {
                startPos = strLength - searchStrLength;
            }
            if (startPos < 0) {
                return -1;
            }
            if (searchStrLength == 0) {
                return startPos;
            }
            for (int i = startPos; i >= 0; --i) {
                if (CharSequenceUtils.regionMatches(str, true, i, searchStr, 0, searchStrLength)) {
                    return i;
                }
            }
            return -1;
        }
    }
    
    private static final class CsStrings extends Strings
    {
        private CsStrings(final boolean nullIsLess) {
            super(false, nullIsLess, null);
        }
        
        @Override
        public int compare(final String s1, final String s2) {
            if (s1 == s2) {
                return 0;
            }
            if (s1 == null) {
                return this.isNullIsLess() ? -1 : 1;
            }
            if (s2 == null) {
                return this.isNullIsLess() ? 1 : -1;
            }
            return s1.compareTo(s2);
        }
        
        @Override
        public boolean contains(final CharSequence seq, final CharSequence searchSeq) {
            return CharSequenceUtils.indexOf(seq, searchSeq, 0) >= 0;
        }
        
        @Override
        public boolean equals(final CharSequence cs1, final CharSequence cs2) {
            if (cs1 == cs2) {
                return true;
            }
            if (cs1 == null || cs2 == null) {
                return false;
            }
            if (cs1.length() != cs2.length()) {
                return false;
            }
            if (cs1 instanceof String && cs2 instanceof String) {
                return cs1.equals(cs2);
            }
            for (int length = cs1.length(), i = 0; i < length; ++i) {
                if (cs1.charAt(i) != cs2.charAt(i)) {
                    return false;
                }
            }
            return true;
        }
        
        @Override
        public boolean equals(final String s1, final String s2) {
            return eq(s1, s2);
        }
        
        @Override
        public int indexOf(final CharSequence seq, final CharSequence searchSeq, final int startPos) {
            return CharSequenceUtils.indexOf(seq, searchSeq, startPos);
        }
        
        @Override
        public int lastIndexOf(final CharSequence seq, final CharSequence searchSeq, final int startPos) {
            return CharSequenceUtils.lastIndexOf(seq, searchSeq, startPos);
        }
    }
}
