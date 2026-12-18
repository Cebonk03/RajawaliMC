// 
// Decompiled by Procyon v0.6.0
// 

package com.google.common.base;

import java.util.regex.Pattern;
import java.util.Locale;
import java.lang.ref.WeakReference;
import com.google.common.annotations.GwtCompatible;

@GwtCompatible
final class Platform
{
    private static final PatternCompiler patternCompiler;
    
    private Platform() {
    }
    
    static CharMatcher precomputeCharMatcher(final CharMatcher matcher) {
        return matcher.precomputedInternal();
    }
    
    static <T extends Enum<T>> Optional<T> getEnumIfPresent(final Class<T> enumClass, final String value) {
        final WeakReference<? extends Enum<?>> ref = Enums.getEnumConstants((Class)enumClass).get(value);
        return (ref == null) ? Optional.absent() : Optional.fromNullable(enumClass.cast(ref.get()));
    }
    
    static String formatCompact4Digits(final double value) {
        return String.format(Locale.ROOT, "%.4g", value);
    }
    
    static boolean stringIsNullOrEmpty(final String string) {
        return string == null || string.isEmpty();
    }
    
    static String nullToEmpty(final String string) {
        return (string == null) ? "" : string;
    }
    
    static String emptyToNull(final String string) {
        return stringIsNullOrEmpty(string) ? null : string;
    }
    
    static String lenientFormat(final String template, final Object... args) {
        return Strings.lenientFormat(template, args);
    }
    
    static String stringValueOf(final Object o) {
        return String.valueOf(o);
    }
    
    static CommonPattern compilePattern(final String pattern) {
        Preconditions.checkNotNull(pattern);
        return Platform.patternCompiler.compile(pattern);
    }
    
    static boolean patternCompilerIsPcreLike() {
        return Platform.patternCompiler.isPcreLike();
    }
    
    private static PatternCompiler loadPatternCompiler() {
        return new JdkPatternCompiler(null);
    }
    
    static {
        patternCompiler = loadPatternCompiler();
    }
    
    private static final class JdkPatternCompiler implements PatternCompiler
    {
        @Override
        public CommonPattern compile(final String pattern) {
            return new JdkPattern(Pattern.compile(pattern));
        }
        
        @Override
        public boolean isPcreLike() {
            return true;
        }
    }
}
