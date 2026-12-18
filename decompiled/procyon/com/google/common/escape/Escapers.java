// 
// Decompiled by Procyon v0.6.0
// 

package com.google.common.escape;

import com.google.errorprone.annotations.CanIgnoreReturnValue;
import java.util.HashMap;
import java.util.Map;
import com.google.common.base.Preconditions;
import com.google.common.annotations.GwtCompatible;

@GwtCompatible
public final class Escapers
{
    private static final Escaper NULL_ESCAPER;
    
    private Escapers() {
    }
    
    public static Escaper nullEscaper() {
        return Escapers.NULL_ESCAPER;
    }
    
    public static Builder builder() {
        return new Builder();
    }
    
    public static String computeReplacement(final CharEscaper escaper, final char c) {
        return stringOrNull(escaper.escape(c));
    }
    
    public static String computeReplacement(final UnicodeEscaper escaper, final int cp) {
        return stringOrNull(escaper.escape(cp));
    }
    
    private static String stringOrNull(final char[] in) {
        return (in == null) ? null : new String(in);
    }
    
    static {
        NULL_ESCAPER = new CharEscaper() {
            @Override
            public String escape(final String string) {
                return Preconditions.checkNotNull(string);
            }
            
            @Override
            protected char[] escape(final char c) {
                return null;
            }
        };
    }
    
    public static final class Builder
    {
        private final Map<Character, String> replacementMap;
        private char safeMin;
        private char safeMax;
        private String unsafeReplacement;
        
        private Builder() {
            this.replacementMap = new HashMap<Character, String>();
            this.safeMin = '\0';
            this.safeMax = '\uffff';
            this.unsafeReplacement = null;
        }
        
        @CanIgnoreReturnValue
        public Builder setSafeRange(final char safeMin, final char safeMax) {
            this.safeMin = safeMin;
            this.safeMax = safeMax;
            return this;
        }
        
        @CanIgnoreReturnValue
        public Builder setUnsafeReplacement(final String unsafeReplacement) {
            this.unsafeReplacement = unsafeReplacement;
            return this;
        }
        
        @CanIgnoreReturnValue
        public Builder addEscape(final char c, final String replacement) {
            Preconditions.checkNotNull(replacement);
            this.replacementMap.put(c, replacement);
            return this;
        }
        
        public Escaper build() {
            return new ArrayBasedCharEscaper(this.replacementMap, this.safeMin, this.safeMax) {
                private final char[] replacementChars = (Builder.this.unsafeReplacement != null) ? Builder.this.unsafeReplacement.toCharArray() : null;
                
                @Override
                protected char[] escapeUnsafe(final char c) {
                    return this.replacementChars;
                }
            };
        }
    }
}
