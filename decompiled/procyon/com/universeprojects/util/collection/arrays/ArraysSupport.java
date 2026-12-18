// 
// Decompiled by Procyon v0.6.0
// 

package com.universeprojects.util.collection.arrays;

public final class ArraysSupport
{
    public static final int SOFT_MAX_ARRAY_LENGTH = 2147483639;
    
    private ArraysSupport() {
    }
    
    public static int newLength(final int oldLength, final int minGrowth, final int prefGrowth) {
        final int prefLength = oldLength + Math.max(minGrowth, prefGrowth);
        if (0 < prefLength && prefLength <= 2147483639) {
            return prefLength;
        }
        return hugeLength(oldLength, minGrowth);
    }
    
    private static int hugeLength(final int oldLength, final int minGrowth) {
        final int minLength = oldLength + minGrowth;
        if (minLength < 0) {
            throw new OutOfMemoryError("Required array length " + oldLength + " + " + minGrowth + " is too large");
        }
        if (minLength <= 2147483639) {
            return 2147483639;
        }
        return minLength;
    }
}
