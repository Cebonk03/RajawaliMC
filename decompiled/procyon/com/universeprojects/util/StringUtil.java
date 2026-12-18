// 
// Decompiled by Procyon v0.6.0
// 

package com.universeprojects.util;

public final class StringUtil
{
    private StringUtil() {
    }
    
    public static boolean isWhitespace(final int c) {
        return c == 32 || c == 10 || c == 9 || c == 13 || c == 12;
    }
    
    public static boolean isLetterOrDigit(final int c) {
        return (c >= 65 && c <= 90) || c == 95 || (c >= 48 && c <= 57);
    }
    
    public static char toUpperCase(final char c) {
        return (c >= 'a' && c <= 'z') ? ((char)(c - ' ')) : c;
    }
    
    public static boolean isLowerCase(final char c) {
        return c >= 'a' && c <= 'z';
    }
}
