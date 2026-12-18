/*
 * Decompiled with CFR 0.152.
 */
package com.universeprojects.util;

public final class StringUtil {
    private static transient /* synthetic */ String MKNGffUcNB = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private StringUtil() {
    }

    public static boolean isWhitespace(int c) {
        return c == 32 || c == 10 || c == 9 || c == 13 || c == 12;
    }

    public static boolean isLetterOrDigit(int c) {
        return c >= 65 && c <= 90 || c == 95 || c >= 48 && c <= 57;
    }

    public static char toUpperCase(char c) {
        return c >= 'a' && c <= 'z' ? (char)(c - 32) : c;
    }

    public static boolean isLowerCase(char c) {
        return c >= 'a' && c <= 'z';
    }
}

